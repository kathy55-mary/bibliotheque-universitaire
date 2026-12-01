package com.inptic.bibliotheque.dto;

import jakarta.validation.constraints.Min;

public class ParametreForm {

    @Min(value = 1, message = "La duree de pret doit etre d'au moins 1 jour.")
    private int dureePretJours;

    @Min(value = 1, message = "Le nombre maximal d'emprunts simultanes doit etre d'au moins 1.")
    private int maxEmpruntsSimultanes;

    @Min(value = 0, message = "Le montant de la penalite par jour ne peut pas etre negatif.")
    private int montantPenaliteParJour;

    public int getDureePretJours() {
        return dureePretJours;
    }

    public void setDureePretJours(int dureePretJours) {
        this.dureePretJours = dureePretJours;
    }

    public int getMaxEmpruntsSimultanes() {
        return maxEmpruntsSimultanes;
    }

    public void setMaxEmpruntsSimultanes(int maxEmpruntsSimultanes) {
        this.maxEmpruntsSimultanes = maxEmpruntsSimultanes;
    }

    public int getMontantPenaliteParJour() {
        return montantPenaliteParJour;
    }

    public void setMontantPenaliteParJour(int montantPenaliteParJour) {
        this.montantPenaliteParJour = montantPenaliteParJour;
    }
}
