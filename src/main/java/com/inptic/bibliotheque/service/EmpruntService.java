package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.*;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final LecteurRepository lecteurRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final PenaliteRepository penaliteRepository;
    private final ParametreBibliothequeRepository parametreRepository;
    private final JournalService journalService;

    public EmpruntService(
            EmpruntRepository empruntRepository,
            LecteurRepository lecteurRepository,
            ExemplaireRepository exemplaireRepository,
            PenaliteRepository penaliteRepository,
            ParametreBibliothequeRepository parametreRepository,
            JournalService journalService) {
        this.empruntRepository = empruntRepository;
        this.lecteurRepository = lecteurRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.penaliteRepository = penaliteRepository;
        this.parametreRepository = parametreRepository;
        this.journalService = journalService;
    }

    public Page<Emprunt> lister(StatutEmprunt statut, Pageable pageable) {
        return empruntRepository.findByStatutOptionnel(statut, pageable);
    }

    public List<Emprunt> listerParLecteur(Long lecteurId) {
        return empruntRepository.findByLecteurIdOrderByDateEmpruntDesc(lecteurId);
    }

    @Transactional
    public Emprunt enregistrerEmprunt(Long lecteurId, Long ouvrageId) {
        Lecteur lecteur = lecteurRepository.findById(lecteurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Lecteur introuvable."));

        if (penaliteRepository.existsByLecteurIdAndStatut(lecteurId, StatutPenalite.IMPAYEE)) {
            throw new MetierException("Ce lecteur possede des penalites impayees et ne peut plus emprunter.");
        }

        ParametreBibliotheque param = obtenirParametres();
        long empruntsActifs = empruntRepository.countByLecteurIdAndDateRetourEffectiveIsNull(lecteurId);
        if (empruntsActifs >= param.getMaxEmpruntsSimultanes()) {
            throw new MetierException("Ce lecteur a atteint le maximum de " + param.getMaxEmpruntsSimultanes() + " emprunts simultanes.");
        }

        Exemplaire exemplaire = exemplaireRepository
                .findFirstByOuvrageIdAndStatut(ouvrageId, StatutExemplaire.DISPONIBLE)
                .orElseThrow(() -> new MetierException("Aucun exemplaire disponible pour cet ouvrage."));

        exemplaire.setStatut(StatutExemplaire.EMPRUNTE);
        exemplaireRepository.save(exemplaire);

        LocalDate dateEmprunt = LocalDate.now();
        Emprunt emprunt = new Emprunt();
        emprunt.setLecteur(lecteur);
        emprunt.setExemplaire(exemplaire);
        emprunt.setDateEmprunt(dateEmprunt);
        emprunt.setDateRetourPrevue(dateEmprunt.plusDays(param.getDureePretJours()));
        emprunt.setStatut(StatutEmprunt.EN_COURS);

        Emprunt sauvegarde = empruntRepository.save(emprunt);
        journalService.enregistrer("Emprunt de '" + exemplaire.getOuvrage().getTitre() + "' par " + lecteur.getNomComplet());
        return sauvegarde;
    }

    @Transactional
    public Emprunt enregistrerRetour(Long empruntId) {
        return enregistrerRetour(empruntId, LocalDate.now());
    }

    @Transactional
    public Emprunt enregistrerRetour(Long empruntId, LocalDate dateRetour) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt introuvable."));

        if (emprunt.getDateRetourEffective() != null) {
            throw new MetierException("Cet emprunt a deja ete retourne.");
        }

        emprunt.setDateRetourEffective(dateRetour);
        emprunt.setStatut(StatutEmprunt.RETOURNE);

        Exemplaire exemplaire = emprunt.getExemplaire();
        exemplaire.setStatut(StatutExemplaire.DISPONIBLE);
        exemplaireRepository.save(exemplaire);

        if (dateRetour.isAfter(emprunt.getDateRetourPrevue())) {
            int joursRetard = (int) ChronoUnit.DAYS.between(emprunt.getDateRetourPrevue(), dateRetour);
            ParametreBibliotheque param = obtenirParametres();
            int montant = joursRetard * param.getMontantPenaliteParJour();

            Penalite penalite = new Penalite();
            penalite.setEmprunt(emprunt);
            penalite.setLecteur(emprunt.getLecteur());
            penalite.setJoursRetard(joursRetard);
            penalite.setMontant(montant);
            penalite.setStatut(StatutPenalite.IMPAYEE);
            penalite.setDateCreation(dateRetour);
            penaliteRepository.save(penalite);
        }

        Emprunt sauvegarde = empruntRepository.save(emprunt);
        journalService.enregistrer("Retour de '" + exemplaire.getOuvrage().getTitre() + "' par " + emprunt.getLecteur().getNomComplet());
        return sauvegarde;
    }

    private ParametreBibliotheque obtenirParametres() {
        return parametreRepository.findAll().stream().findFirst().orElseGet(ParametreBibliotheque::new);
    }
}
