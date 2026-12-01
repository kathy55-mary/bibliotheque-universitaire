package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.dto.ParametreForm;
import com.inptic.bibliotheque.dto.UtilisateurForm;
import com.inptic.bibliotheque.entity.ParametreBibliotheque;
import com.inptic.bibliotheque.entity.Role;
import com.inptic.bibliotheque.entity.Utilisateur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/comptes")
    public String listerComptes(Model model) {
        model.addAttribute("utilisateurs", adminService.listerUtilisateurs());
        return "admin/comptes";
    }

    @GetMapping("/comptes/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("utilisateurForm", new UtilisateurForm());
        model.addAttribute("roles", Role.values());
        return "admin/compte-formulaire";
    }

    @GetMapping("/comptes/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Utilisateur utilisateur = adminService.trouverUtilisateur(id);
        UtilisateurForm form = new UtilisateurForm();
        form.setId(utilisateur.getId());
        form.setUsername(utilisateur.getUsername());
        form.setNomComplet(utilisateur.getNomComplet());
        form.setRole(utilisateur.getRole());
        form.setActif(utilisateur.isActif());
        model.addAttribute("utilisateurForm", form);
        model.addAttribute("roles", Role.values());
        return "admin/compte-formulaire";
    }

    @PostMapping("/comptes/enregistrer")
    public String enregistrerCompte(
            @Valid @ModelAttribute("utilisateurForm") UtilisateurForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "admin/compte-formulaire";
        }
        try {
            if (form.getId() == null) {
                adminService.creerUtilisateur(form);
                redirectAttributes.addFlashAttribute("succes", "Compte cree avec succes.");
            } else {
                adminService.modifierUtilisateur(form.getId(), form);
                redirectAttributes.addFlashAttribute("succes", "Compte modifie avec succes.");
            }
            return "redirect:/admin/comptes";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("roles", Role.values());
            return "admin/compte-formulaire";
        }
    }

    @PostMapping("/comptes/supprimer/{id}")
    public String supprimerCompte(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.supprimerUtilisateur(id);
        redirectAttributes.addFlashAttribute("succes", "Compte supprime avec succes.");
        return "redirect:/admin/comptes";
    }

    @GetMapping("/parametres")
    public String afficherParametres(Model model) {
        ParametreBibliotheque param = adminService.obtenirParametres();
        ParametreForm form = new ParametreForm();
        form.setDureePretJours(param.getDureePretJours());
        form.setMaxEmpruntsSimultanes(param.getMaxEmpruntsSimultanes());
        form.setMontantPenaliteParJour(param.getMontantPenaliteParJour());
        model.addAttribute("parametreForm", form);
        return "admin/parametres";
    }

    @PostMapping("/parametres")
    public String enregistrerParametres(
            @Valid @ModelAttribute("parametreForm") ParametreForm form,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/parametres";
        }
        adminService.mettreAJourParametres(form);
        redirectAttributes.addFlashAttribute("succes", "Parametres mis a jour avec succes.");
        return "redirect:/admin/parametres";
    }

    @GetMapping("/journal")
    public String afficherJournal(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("journalPage", adminService.listerJournal(PageRequest.of(page, 12)));
        return "admin/journal";
    }
}
