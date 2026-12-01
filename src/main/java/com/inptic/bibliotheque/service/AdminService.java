package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.dto.ParametreForm;
import com.inptic.bibliotheque.dto.UtilisateurForm;
import com.inptic.bibliotheque.entity.JournalAction;
import com.inptic.bibliotheque.entity.ParametreBibliotheque;
import com.inptic.bibliotheque.entity.Utilisateur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.JournalActionRepository;
import com.inptic.bibliotheque.repository.ParametreBibliothequeRepository;
import com.inptic.bibliotheque.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final ParametreBibliothequeRepository parametreRepository;
    private final JournalActionRepository journalActionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journalService;

    public AdminService(
            UtilisateurRepository utilisateurRepository,
            ParametreBibliothequeRepository parametreRepository,
            JournalActionRepository journalActionRepository,
            PasswordEncoder passwordEncoder,
            JournalService journalService) {
        this.utilisateurRepository = utilisateurRepository;
        this.parametreRepository = parametreRepository;
        this.journalActionRepository = journalActionRepository;
        this.passwordEncoder = passwordEncoder;
        this.journalService = journalService;
    }

    public List<Utilisateur> listerUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable."));
    }

    @Transactional
    public Utilisateur creerUtilisateur(UtilisateurForm form) {
        if (utilisateurRepository.existsByUsername(form.getUsername().trim())) {
            throw new MetierException("Ce nom d'utilisateur est deja utilise.");
        }
        if (form.getMotDePasse() == null || form.getMotDePasse().length() < 6) {
            throw new MetierException("Le mot de passe doit contenir au moins 6 caracteres.");
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(form.getUsername().trim());
        utilisateur.setMotDePasse(passwordEncoder.encode(form.getMotDePasse()));
        utilisateur.setNomComplet(form.getNomComplet().trim());
        utilisateur.setRole(form.getRole());
        utilisateur.setActif(form.isActif());
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);
        journalService.enregistrer("Creation du compte utilisateur : " + sauvegarde.getUsername());
        return sauvegarde;
    }

    @Transactional
    public Utilisateur modifierUtilisateur(Long id, UtilisateurForm form) {
        Utilisateur utilisateur = trouverUtilisateur(id);
        utilisateur.setNomComplet(form.getNomComplet().trim());
        utilisateur.setRole(form.getRole());
        utilisateur.setActif(form.isActif());
        if (form.getMotDePasse() != null && !form.getMotDePasse().isBlank()) {
            if (form.getMotDePasse().length() < 6) {
                throw new MetierException("Le mot de passe doit contenir au moins 6 caracteres.");
            }
            utilisateur.setMotDePasse(passwordEncoder.encode(form.getMotDePasse()));
        }
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);
        journalService.enregistrer("Modification du compte utilisateur : " + sauvegarde.getUsername());
        return sauvegarde;
    }

    @Transactional
    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = trouverUtilisateur(id);
        String username = utilisateur.getUsername();
        utilisateurRepository.delete(utilisateur);
        journalService.enregistrer("Suppression du compte utilisateur : " + username);
    }

    public ParametreBibliotheque obtenirParametres() {
        return parametreRepository.findAll().stream().findFirst().orElseGet(() -> {
            ParametreBibliotheque defaut = new ParametreBibliotheque();
            return parametreRepository.save(defaut);
        });
    }

    @Transactional
    public void mettreAJourParametres(ParametreForm form) {
        ParametreBibliotheque param = obtenirParametres();
        param.setDureePretJours(form.getDureePretJours());
        param.setMaxEmpruntsSimultanes(form.getMaxEmpruntsSimultanes());
        param.setMontantPenaliteParJour(form.getMontantPenaliteParJour());
        parametreRepository.save(param);
        journalService.enregistrer("Mise a jour des parametres de la bibliotheque");
    }

    public Page<JournalAction> listerJournal(Pageable pageable) {
        return journalActionRepository.findAllByOrderByDateActionDesc(pageable);
    }
}
