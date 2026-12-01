package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.entity.Lecteur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.LecteurService;
import com.inptic.bibliotheque.service.ReservationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final LecteurService lecteurService;

    public ReservationController(ReservationService reservationService, LecteurService lecteurService) {
        this.reservationService = reservationService;
        this.lecteurService = lecteurService;
    }

    @GetMapping
    public String listerToutes(Model model) {
        model.addAttribute("reservations", reservationService.listerToutes());
        return "reservations/liste";
    }

    @GetMapping("/mes-reservations")
    public String mesReservations(Authentication authentication, Model model) {
        Lecteur lecteur = lecteurService.trouverParUsername(authentication.getName());
        model.addAttribute("reservations", reservationService.listerParLecteur(lecteur.getId()));
        return "reservations/liste";
    }

    @PostMapping("/reserver/{ouvrageId}")
    public String reserver(
            @PathVariable Long ouvrageId,
            @RequestParam(required = false) Long lecteurId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            Long cibleLecteurId = lecteurId;
            if (cibleLecteurId == null) {
                cibleLecteurId = lecteurService.trouverParUsername(authentication.getName()).getId();
            }
            reservationService.reserver(cibleLecteurId, ouvrageId);
            redirectAttributes.addFlashAttribute("succes", "Ouvrage reserve avec succes.");
        } catch (MetierException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/ouvrages";
    }

    @PostMapping("/honorer/{id}")
    public String honorer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reservationService.honorer(id);
        redirectAttributes.addFlashAttribute("succes", "Reservation marquee comme honoree.");
        return "redirect:/reservations";
    }

    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        reservationService.annuler(id);
        redirectAttributes.addFlashAttribute("succes", "Reservation annulee.");
        boolean estEtudiant = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ETUDIANT"));
        return estEtudiant ? "redirect:/reservations/mes-reservations" : "redirect:/reservations";
    }
}
