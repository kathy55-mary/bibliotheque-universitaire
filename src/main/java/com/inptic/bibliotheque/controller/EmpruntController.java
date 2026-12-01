package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.dto.EmpruntForm;
import com.inptic.bibliotheque.entity.Lecteur;
import com.inptic.bibliotheque.entity.StatutEmprunt;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.EmpruntService;
import com.inptic.bibliotheque.service.LecteurService;
import com.inptic.bibliotheque.service.OuvrageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    private final EmpruntService empruntService;
    private final LecteurService lecteurService;
    private final OuvrageService ouvrageService;

    public EmpruntController(
            EmpruntService empruntService,
            LecteurService lecteurService,
            OuvrageService ouvrageService) {
        this.empruntService = empruntService;
        this.lecteurService = lecteurService;
        this.ouvrageService = ouvrageService;
    }

    @GetMapping
    public String lister(
            @RequestParam(required = false) StatutEmprunt statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateEmprunt"));
        model.addAttribute("emprunts", empruntService.lister(statut, pageable));
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutEmprunt.values());
        return "emprunts/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireEmprunt(Model model) {
        model.addAttribute("empruntForm", new EmpruntForm());
        model.addAttribute("lecteurs", lecteurService.listerTous());
        model.addAttribute("ouvrages", ouvrageService.listerTous());
        return "emprunts/formulaire";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("empruntForm") EmpruntForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("lecteurs", lecteurService.listerTous());
            model.addAttribute("ouvrages", ouvrageService.listerTous());
            return "emprunts/formulaire";
        }
        try {
            empruntService.enregistrerEmprunt(form.getLecteurId(), form.getOuvrageId());
            redirectAttributes.addFlashAttribute("succes", "Emprunt enregistre avec succes.");
            return "redirect:/emprunts";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("lecteurs", lecteurService.listerTous());
            model.addAttribute("ouvrages", ouvrageService.listerTous());
            return "emprunts/formulaire";
        }
    }

    @PostMapping("/retour/{id}")
    public String retourner(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            empruntService.enregistrerRetour(id);
            redirectAttributes.addFlashAttribute("succes", "Retour enregistre avec succes.");
        } catch (MetierException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/emprunts";
    }

    @GetMapping("/mes-emprunts")
    public String mesEmprunts(Authentication authentication, Model model) {
        Lecteur lecteur = lecteurService.trouverParUsername(authentication.getName());
        model.addAttribute("emprunts", empruntService.listerParLecteur(lecteur.getId()));
        model.addAttribute("lecteur", lecteur);
        return "emprunts/mes-emprunts";
    }
}
