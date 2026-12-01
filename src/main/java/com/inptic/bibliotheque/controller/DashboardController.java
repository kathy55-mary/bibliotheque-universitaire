package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.service.StatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final StatistiqueService statistiqueService;

    public DashboardController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalOuvrages", statistiqueService.totalOuvrages());
        model.addAttribute("exemplairesDisponibles", statistiqueService.exemplairesDisponibles());
        model.addAttribute("totalLecteurs", statistiqueService.totalLecteurs());
        model.addAttribute("empruntsEnCours", statistiqueService.empruntsEnCours());
        model.addAttribute("empruntsEnRetard", statistiqueService.empruntsEnRetard());
        model.addAttribute("penalitesImpayees", statistiqueService.penalitesImpayees());
        model.addAttribute("reservationsEnAttente", statistiqueService.reservationsEnAttente());
        model.addAttribute("topOuvrages", statistiqueService.ouvragesLesPlusEmpruntes(5));
        return "dashboard";
    }
}
