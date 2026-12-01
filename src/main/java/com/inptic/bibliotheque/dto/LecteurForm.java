package com.inptic.bibliotheque.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LecteurForm {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas depasser 100 caracteres.")
    private String nom;

    @NotBlank(message = "Le prenom est obligatoire.")
    @Size(max = 100, message = "Le prenom ne doit pas depasser 100 caracteres.")
    private String prenom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 150, message = "L'e-mail ne doit pas depasser 150 caracteres.")
    private String email;

    @Size(max = 30, message = "Le telephone ne doit pas depasser 30 caracteres.")
    private String telephone;

    @NotBlank(message = "La filiere est obligatoire.")
    @Size(max = 100, message = "La filiere ne doit pas depasser 100 caracteres.")
    private String filiere;

    private String username;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
