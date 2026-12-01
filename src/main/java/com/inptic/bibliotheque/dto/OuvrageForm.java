package com.inptic.bibliotheque.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OuvrageForm {

    private Long id;

    @NotBlank(message = "L'ISBN est obligatoire.")
    @Size(max = 30, message = "L'ISBN ne doit pas depasser 30 caracteres.")
    private String isbn;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 200, message = "Le titre ne doit pas depasser 200 caracteres.")
    private String titre;

    @NotBlank(message = "L'auteur est obligatoire.")
    @Size(max = 150, message = "L'auteur ne doit pas depasser 150 caracteres.")
    private String auteur;

    @NotBlank(message = "La categorie est obligatoire.")
    @Size(max = 100, message = "La categorie ne doit pas depasser 100 caracteres.")
    private String categorie;

    @Min(value = 1, message = "Le nombre d'exemplaires doit etre au moins egal a 1.")
    private int nombreExemplaires = 1;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getNombreExemplaires() {
        return nombreExemplaires;
    }

    public void setNombreExemplaires(int nombreExemplaires) {
        this.nombreExemplaires = nombreExemplaires;
    }
}
