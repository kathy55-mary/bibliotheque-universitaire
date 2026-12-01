package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.dto.OuvrageForm;
import com.inptic.bibliotheque.entity.Exemplaire;
import com.inptic.bibliotheque.entity.Ouvrage;
import com.inptic.bibliotheque.entity.StatutExemplaire;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.EmpruntRepository;
import com.inptic.bibliotheque.repository.ExemplaireRepository;
import com.inptic.bibliotheque.repository.OuvrageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OuvrageService {

    private final OuvrageRepository ouvrageRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final EmpruntRepository empruntRepository;
    private final JournalService journalService;

    public OuvrageService(
            OuvrageRepository ouvrageRepository,
            ExemplaireRepository exemplaireRepository,
            EmpruntRepository empruntRepository,
            JournalService journalService) {
        this.ouvrageRepository = ouvrageRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.empruntRepository = empruntRepository;
        this.journalService = journalService;
    }

    public Page<Ouvrage> rechercher(String titre, String auteur, String categorie, Pageable pageable) {
        return ouvrageRepository.rechercherMulticriteres(titre, auteur, categorie, pageable);
    }

    public List<Ouvrage> listerTous() {
        return ouvrageRepository.findAll();
    }

    public List<String> listerCategories() {
        return ouvrageRepository.findAllCategories();
    }

    public Ouvrage trouverParId(Long id) {
        return ouvrageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Ouvrage introuvable avec l'identifiant : " + id));
    }

    @Transactional
    public Ouvrage creer(OuvrageForm form) {
        if (ouvrageRepository.existsByIsbn(form.getIsbn().trim())) {
            throw new MetierException("Un ouvrage avec cet ISBN existe deja.");
        }
        Ouvrage ouvrage = new Ouvrage();
        ouvrage.setIsbn(form.getIsbn().trim());
        ouvrage.setTitre(form.getTitre().trim());
        ouvrage.setAuteur(form.getAuteur().trim());
        ouvrage.setCategorie(form.getCategorie().trim());
        ouvrage.setNombreExemplaires(form.getNombreExemplaires());
        Ouvrage sauvegarde = ouvrageRepository.save(ouvrage);

        for (int i = 1; i <= form.getNombreExemplaires(); i++) {
            Exemplaire exemplaire = new Exemplaire();
            exemplaire.setOuvrage(sauvegarde);
            exemplaire.setStatut(StatutExemplaire.DISPONIBLE);
            exemplaire.setCodeExemplaire("EX-" + String.format("%03d", sauvegarde.getId()) + "-" + i);
            exemplaireRepository.save(exemplaire);
        }

        journalService.enregistrer("Ajout de l'ouvrage : " + sauvegarde.getTitre() + " (" + sauvegarde.getIsbn() + ")");
        return sauvegarde;
    }

    @Transactional
    public Ouvrage modifier(Long id, OuvrageForm form) {
        Ouvrage ouvrage = trouverParId(id);
        if (ouvrageRepository.existsByIsbnAndIdNot(form.getIsbn().trim(), id)) {
            throw new MetierException("Un autre ouvrage utilise deja cet ISBN.");
        }

        long empruntes = exemplaireRepository.countByOuvrageIdAndStatut(id, StatutExemplaire.EMPRUNTE);
        if (form.getNombreExemplaires() < empruntes) {
            throw new MetierException("Impossible de reduire le nombre d'exemplaires en dessous des exemplaires actuellement empruntes (" + empruntes + ").");
        }

        ouvrage.setIsbn(form.getIsbn().trim());
        ouvrage.setTitre(form.getTitre().trim());
        ouvrage.setAuteur(form.getAuteur().trim());
        ouvrage.setCategorie(form.getCategorie().trim());

        int actuel = ouvrage.getExemplaires().size();
        int cible = form.getNombreExemplaires();
        if (cible > actuel) {
            for (int i = actuel + 1; i <= cible; i++) {
                Exemplaire exemplaire = new Exemplaire();
                exemplaire.setOuvrage(ouvrage);
                exemplaire.setStatut(StatutExemplaire.DISPONIBLE);
                exemplaire.setCodeExemplaire("EX-" + String.format("%03d", ouvrage.getId()) + "-" + i + "-" + System.currentTimeMillis() % 1000);
                exemplaireRepository.save(exemplaire);
            }
        } else if (cible < actuel) {
            int aSupprimer = actuel - cible;
            List<Exemplaire> disponibles = ouvrage.getExemplaires().stream()
                    .filter(e -> e.getStatut() == StatutExemplaire.DISPONIBLE)
                    .toList();
            for (int i = 0; i < aSupprimer && i < disponibles.size(); i++) {
                Exemplaire ex = disponibles.get(i);
                ouvrage.getExemplaires().remove(ex);
                exemplaireRepository.delete(ex);
            }
        }
        ouvrage.setNombreExemplaires(cible);
        Ouvrage sauvegarde = ouvrageRepository.save(ouvrage);
        journalService.enregistrer("Modification de l'ouvrage : " + sauvegarde.getTitre());
        return sauvegarde;
    }

    @Transactional
    public void supprimer(Long id) {
        Ouvrage ouvrage = trouverParId(id);
        if (empruntRepository.existsByExemplaireOuvrageIdAndDateRetourEffectiveIsNull(id)) {
            throw new MetierException("Impossible de supprimer un ouvrage dont des exemplaires sont en cours d'emprunt.");
        }
        String titre = ouvrage.getTitre();
        ouvrageRepository.delete(ouvrage);
        journalService.enregistrer("Suppression de l'ouvrage : " + titre);
    }
}
