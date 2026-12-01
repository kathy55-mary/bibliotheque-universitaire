package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.dto.OuvrageForm;
import com.inptic.bibliotheque.entity.Ouvrage;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.OuvrageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ouvrages")
public class OuvrageController {

    private final OuvrageService ouvrageService;

    public OuvrageController(OuvrageService ouvrageService) {
        this.ouvrageService = ouvrageService;
    }

    @GetMapping
    public String lister(
            @RequestParam(defaultValue = "") String titre,
            @RequestParam(defaultValue = "") String auteur,
            @RequestParam(defaultValue = "") String categorie,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "titre") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model model) {

        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
        Page<Ouvrage> ouvrages = ouvrageService.rechercher(titre, auteur, categorie, pageable);

        model.addAttribute("ouvrages", ouvrages);
        model.addAttribute("categories", ouvrageService.listerCategories());
        model.addAttribute("titre", titre);
        model.addAttribute("auteur", auteur);
        model.addAttribute("categorie", categorie);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "ouvrages/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("ouvrageForm", new OuvrageForm());
        return "ouvrages/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Ouvrage ouvrage = ouvrageService.trouverParId(id);
        OuvrageForm form = new OuvrageForm();
        form.setId(ouvrage.getId());
        form.setIsbn(ouvrage.getIsbn());
        form.setTitre(ouvrage.getTitre());
        form.setAuteur(ouvrage.getAuteur());
        form.setCategorie(ouvrage.getCategorie());
        form.setNombreExemplaires(ouvrage.getNombreExemplaires());
        model.addAttribute("ouvrageForm", form);
        return "ouvrages/formulaire";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("ouvrageForm") OuvrageForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "ouvrages/formulaire";
        }
        try {
            if (form.getId() == null) {
                ouvrageService.creer(form);
                redirectAttributes.addFlashAttribute("succes", "Ouvrage ajoute au catalogue avec succes.");
            } else {
                ouvrageService.modifier(form.getId(), form);
                redirectAttributes.addFlashAttribute("succes", "Ouvrage modifie avec succes.");
            }
            return "redirect:/ouvrages";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            return "ouvrages/formulaire";
        }
    }

    @PostMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ouvrageService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Ouvrage supprime avec succes.");
        } catch (MetierException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/ouvrages";
    }
}
