package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.entity.Lecteur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.LecteurService;
import com.inptic.bibliotheque.service.PenaliteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/penalites")
public class PenaliteController {

    private final PenaliteService penaliteService;
    private final LecteurService lecteurService;

    public PenaliteController(PenaliteService penaliteService, LecteurService lecteurService) {
        this.penaliteService = penaliteService;
        this.lecteurService = lecteurService;
    }

    @GetMapping
    public String listerToutes(Model model) {
        model.addAttribute("penalites", penaliteService.listerToutes());
        return "penalites/liste";
    }

    @GetMapping("/mes-penalites")
    public String mesPenalites(Authentication authentication, Model model) {
        Lecteur lecteur = lecteurService.trouverParUsername(authentication.getName());
        model.addAttribute("penalites", penaliteService.listerParLecteur(lecteur.getId()));
        return "penalites/liste";
    }

    @PostMapping("/payer/{id}")
    public String payer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            penaliteService.payer(id);
            redirectAttributes.addFlashAttribute("succes", "Penalite encaissee avec succes.");
        } catch (MetierException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/penalites";
    }
}
