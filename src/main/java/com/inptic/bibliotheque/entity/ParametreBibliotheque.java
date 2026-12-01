package com.inptic.bibliotheque.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parametre_bibliotheque")
public class ParametreBibliotheque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "duree_pret_jours", nullable = false)
    private int dureePretJours = 14;

    @Column(name = "max_emprunts_simultanes", nullable = false)
    private int maxEmpruntsSimultanes = 3;

    @Column(name = "montant_penalite_par_jour", nullable = false)
    private int montantPenaliteParJour = 500;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
