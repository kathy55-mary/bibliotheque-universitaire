package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.dto.LecteurForm;
import com.inptic.bibliotheque.entity.Lecteur;
import com.inptic.bibliotheque.entity.Utilisateur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.EmpruntRepository;
import com.inptic.bibliotheque.repository.LecteurRepository;
import com.inptic.bibliotheque.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class LecteurService {

    private final LecteurRepository lecteurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmpruntRepository empruntRepository;
    private final JournalService journalService;

    public LecteurService(
            LecteurRepository lecteurRepository,
            UtilisateurRepository utilisateurRepository,
            EmpruntRepository empruntRepository,
            JournalService journalService) {
        this.lecteurRepository = lecteurRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.empruntRepository = empruntRepository;
        this.journalService = journalService;
    }

    public Page<Lecteur> rechercher(String motCle, Pageable pageable) {
        return lecteurRepository.rechercher(motCle, pageable);
    }

    public List<Lecteur> listerTous() {
        return lecteurRepository.findAll();
    }

    public Lecteur trouverParId(Long id) {
        return lecteurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Lecteur introuvable avec l'identifiant : " + id));
    }

    public Lecteur trouverParUsername(String username) {
        return lecteurRepository.findByUtilisateurUsername(username)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucune fiche lecteur associee au compte : " + username));
    }

    @Transactional
    public Lecteur creer(LecteurForm form) {
        if (lecteurRepository.existsByEmail(form.getEmail().trim())) {
            throw new MetierException("Un lecteur avec cette adresse e-mail existe deja.");
        }
        Lecteur lecteur = new Lecteur();
        lecteur.setNom(form.getNom().trim());
        lecteur.setPrenom(form.getPrenom().trim());
        lecteur.setEmail(form.getEmail().trim());
        lecteur.setTelephone(form.getTelephone() != null ? form.getTelephone().trim() : null);
        lecteur.setFiliere(form.getFiliere().trim());
        lecteur.setDateInscription(LocalDate.now());
        lecteur.setNumeroCarte(genererNumeroCarte());

        if (form.getUsername() != null && !form.getUsername().isBlank()) {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(form.getUsername().trim())
                    .orElseThrow(() -> new MetierException("Compte utilisateur introuvable : " + form.getUsername()));
            lecteur.setUtilisateur(utilisateur);
        }

        Lecteur sauvegarde = lecteurRepository.save(lecteur);
        journalService.enregistrer("Inscription du lecteur : " + sauvegarde.getNomComplet() + " (" + sauvegarde.getNumeroCarte() + ")");
        return sauvegarde;
    }

    @Transactional
    public Lecteur modifier(Long id, LecteurForm form) {
        Lecteur lecteur = trouverParId(id);
        if (lecteurRepository.existsByEmailAndIdNot(form.getEmail().trim(), id)) {
            throw new MetierException("Un autre lecteur utilise deja cette adresse e-mail.");
        }
        lecteur.setNom(form.getNom().trim());
        lecteur.setPrenom(form.getPrenom().trim());
        lecteur.setEmail(form.getEmail().trim());
        lecteur.setTelephone(form.getTelephone() != null ? form.getTelephone().trim() : null);
        lecteur.setFiliere(form.getFiliere().trim());

        Lecteur sauvegarde = lecteurRepository.save(lecteur);
        journalService.enregistrer("Modification du lecteur : " + sauvegarde.getNomComplet());
        return sauvegarde;
    }

    @Transactional
    public void supprimer(Long id) {
        Lecteur lecteur = trouverParId(id);
        if (empruntRepository.existsByLecteurIdAndDateRetourEffectiveIsNull(id)) {
            throw new MetierException("Impossible de supprimer un lecteur ayant des emprunts en cours.");
        }
        String nom = lecteur.getNomComplet();
        lecteurRepository.delete(lecteur);
        journalService.enregistrer("Suppression du lecteur : " + nom);
    }

    private String genererNumeroCarte() {
        int annee = LocalDate.now().getYear();
        long compteur = lecteurRepository.count() + 1;
        String numero = String.format("LECT-%d-%04d", annee, compteur);
        while (lecteurRepository.existsByNumeroCarte(numero)) {
            compteur++;
            numero = String.format("LECT-%d-%04d", annee, compteur);
        }
        return numero;
    }
}
