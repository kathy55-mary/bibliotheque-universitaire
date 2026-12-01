package com.inptic.bibliotheque.controller;

import com.inptic.bibliotheque.dto.LecteurForm;
import com.inptic.bibliotheque.entity.Lecteur;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.service.LecteurService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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
@RequestMapping("/lecteurs")
public class LecteurController {

    private final LecteurService lecteurService;

    public LecteurController(LecteurService lecteurService) {
        this.lecteurService = lecteurService;
    }

    @GetMapping
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "nom") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model model) {

        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
        Page<Lecteur> lecteurs = lecteurService.rechercher(motCle, pageable);

        model.addAttribute("lecteurs", lecteurs);
        model.addAttribute("motCle", motCle);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "lecteurs/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("lecteurForm", new LecteurForm());
        return "lecteurs/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Lecteur lecteur = lecteurService.trouverParId(id);
        LecteurForm form = new LecteurForm();
        form.setId(lecteur.getId());
        form.setNom(lecteur.getNom());
        form.setPrenom(lecteur.getPrenom());
        form.setEmail(lecteur.getEmail());
        form.setTelephone(lecteur.getTelephone());
        form.setFiliere(lecteur.getFiliere());
        model.addAttribute("lecteurForm", form);
        return "lecteurs/formulaire";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("lecteurForm") LecteurForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "lecteurs/formulaire";
        }
        try {
            if (form.getId() == null) {
                lecteurService.creer(form);
                redirectAttributes.addFlashAttribute("succes", "Lecteur inscrit et carte generee avec succes.");
            } else {
                lecteurService.modifier(form.getId(), form);
                redirectAttributes.addFlashAttribute("succes", "Fiche lecteur modifiee avec succes.");
            }
            return "redirect:/lecteurs";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            return "lecteurs/formulaire";
        }
    }

    @GetMapping("/carte/{id}")
    public String afficherCarte(@PathVariable Long id, Model model) {
        model.addAttribute("lecteur", lecteurService.trouverParId(id));
        return "lecteurs/carte";
    }

    @GetMapping("/ma-carte")
    public String afficherMaCarte(Authentication authentication, Model model) {
        model.addAttribute("lecteur", lecteurService.trouverParUsername(authentication.getName()));
        return "lecteurs/carte";
    }

    @PostMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            lecteurService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Lecteur supprime avec succes.");
        } catch (MetierException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/lecteurs";
    }
}
