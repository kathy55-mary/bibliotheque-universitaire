package com.inptic.bibliotheque.dto;

import jakarta.validation.constraints.NotNull;

public class EmpruntForm {

    @NotNull(message = "Veuillez selectionner un lecteur.")
    private Long lecteurId;

    @NotNull(message = "Veuillez selectionner un ouvrage.")
    private Long ouvrageId;

    public Long getLecteurId() {
        return lecteurId;
    }

    public void setLecteurId(Long lecteurId) {
        this.lecteurId = lecteurId;
    }

    public Long getOuvrageId() {
        return ouvrageId;
    }

    public void setOuvrageId(Long ouvrageId) {
        this.ouvrageId = ouvrageId;
    }
}
