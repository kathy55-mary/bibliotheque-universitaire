package com.inptic.bibliotheque.exception;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public String handleNotFound(RessourceIntrouvableException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(MetierException.class)
    public String handleMetier(MetierException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/erreur";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(Model model) {
        model.addAttribute("message", "Vous n'avez pas l'autorisation d'acceder a cette ressource.");
        return "error/403";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        model.addAttribute("message", "Une erreur technique est survenue : " + ex.getMessage());
        return "error/erreur";
    }
}
