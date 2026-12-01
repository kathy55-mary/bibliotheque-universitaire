package com.inptic.bibliotheque.config;

import com.inptic.bibliotheque.entity.*;
import com.inptic.bibliotheque.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ParametreBibliothequeRepository parametreRepository;
    private final OuvrageRepository ouvrageRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final LecteurRepository lecteurRepository;
    private final EmpruntRepository empruntRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.password}")
    private String demoPassword;

    public DataInitializer(
            UtilisateurRepository utilisateurRepository,
            ParametreBibliothequeRepository parametreRepository,
            OuvrageRepository ouvrageRepository,
            ExemplaireRepository exemplaireRepository,
            LecteurRepository lecteurRepository,
            EmpruntRepository empruntRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.parametreRepository = parametreRepository;
        this.ouvrageRepository = ouvrageRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.lecteurRepository = lecteurRepository;
        this.empruntRepository = empruntRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (parametreRepository.count() == 0) {
            ParametreBibliotheque param = new ParametreBibliotheque();
            param.setDureePretJours(14);
            param.setMaxEmpruntsSimultanes(3);
            param.setMontantPenaliteParJour(500);
            parametreRepository.save(param);
        }

        if (utilisateurRepository.count() == 0) {
            Utilisateur admin = new Utilisateur();
            admin.setUsername("admin");
            admin.setMotDePasse(passwordEncoder.encode(demoPassword));
            admin.setNomComplet("Administrateur Systeme");
            admin.setRole(Role.ADMIN);
            utilisateurRepository.save(admin);

            Utilisateur biblio = new Utilisateur();
            biblio.setUsername("bibliothecaire");
            biblio.setMotDePasse(passwordEncoder.encode(demoPassword));
            biblio.setNomComplet("Claire Mboumba");
            biblio.setRole(Role.BIBLIOTHECAIRE);
            utilisateurRepository.save(biblio);

            Utilisateur etu1 = new Utilisateur();
            etu1.setUsername("etudiant1");
            etu1.setMotDePasse(passwordEncoder.encode(demoPassword));
            etu1.setNomComplet("Kevin Ndong");
            etu1.setRole(Role.ETUDIANT);
            utilisateurRepository.save(etu1);

            Utilisateur etu2 = new Utilisateur();
            etu2.setUsername("etudiant2");
            etu2.setMotDePasse(passwordEncoder.encode(demoPassword));
            etu2.setNomComplet("Amina Moussavou");
            etu2.setRole(Role.ETUDIANT);
            utilisateurRepository.save(etu2);

            if (lecteurRepository.count() == 0) {
                Lecteur l1 = new Lecteur();
                l1.setNumeroCarte("LECT-2026-0001");
                l1.setNom("Ndong");
                l1.setPrenom("Kevin");
                l1.setEmail("kevin.ndong@inptic.ga");
                l1.setTelephone("074001122");
                l1.setFiliere("Genie Informatique L2");
                l1.setDateInscription(LocalDate.now().minusMonths(2));
                l1.setUtilisateur(etu1);
                lecteurRepository.save(l1);

                Lecteur l2 = new Lecteur();
                l2.setNumeroCarte("LECT-2026-0002");
                l2.setNom("Moussavou");
                l2.setPrenom("Amina");
                l2.setEmail("amina.moussavou@inptic.ga");
                l2.setTelephone("066112233");
                l2.setFiliere("Reseaux et Telecommunications L2");
                l2.setDateInscription(LocalDate.now().minusMonths(1));
                l2.setUtilisateur(etu2);
                lecteurRepository.save(l2);
            }
        }

        if (ouvrageRepository.count() == 0) {
            creerOuvrageAvecExemplaires("978-2-10-081234-1", "Programmation Java et Spring Boot", "Jean-Marc Doudoux", "Informatique", 3);
            creerOuvrageAvecExemplaires("978-2-212-67890-2", "Bases de donnees relationnelles et SQL", "Laurent Audibert", "Informatique", 2);
            creerOuvrageAvecExemplaires("978-2-7440-7512-4", "Architecture logicielle et Design Patterns", "Robert C. Martin", "Genie Logiciel", 1);
            creerOuvrageAvecExemplaires("978-2-10-079845-3", "Reseaux informatiques et protocoles TCP/IP", "Andrew Tanenbaum", "Reseaux", 2);
            creerOuvrageAvecExemplaires("978-2-07-036822-8", "Analyse mathematique pour l'ingenieur", "Walter Rudin", "Mathematiques", 2);
            creerOuvrageAvecExemplaires("978-2-212-55110-5", "Securite des applications web", "Olivier Leveque", "Cybersecurite", 1);
        }

        if (empruntRepository.count() == 0) {
            List<Lecteur> lecteurs = lecteurRepository.findAll();
            List<Ouvrage> ouvrages = ouvrageRepository.findAll();
            if (!lecteurs.isEmpty() && ouvrages.size() >= 3) {
                Lecteur l1 = lecteurs.get(0);
                Exemplaire ex1 = exemplaireRepository.findFirstByOuvrageIdAndStatut(ouvrages.get(0).getId(), StatutExemplaire.DISPONIBLE).orElse(null);
                if (ex1 != null) {
                    ex1.setStatut(StatutExemplaire.EMPRUNTE);
                    exemplaireRepository.save(ex1);
                    Emprunt emp1 = new Emprunt();
                    emp1.setLecteur(l1);
                    emp1.setExemplaire(ex1);
                    emp1.setDateEmprunt(LocalDate.now().minusDays(4));
                    emp1.setDateRetourPrevue(LocalDate.now().plusDays(10));
                    emp1.setStatut(StatutEmprunt.EN_COURS);
                    empruntRepository.save(emp1);
                }

                Exemplaire ex3 = exemplaireRepository.findFirstByOuvrageIdAndStatut(ouvrages.get(2).getId(), StatutExemplaire.DISPONIBLE).orElse(null);
                if (ex3 != null) {
                    ex3.setStatut(StatutExemplaire.EMPRUNTE);
                    exemplaireRepository.save(ex3);
                    Emprunt emp2 = new Emprunt();
                    emp2.setLecteur(l1);
                    emp2.setExemplaire(ex3);
                    emp2.setDateEmprunt(LocalDate.now().minusDays(18));
                    emp2.setDateRetourPrevue(LocalDate.now().minusDays(4));
                    emp2.setStatut(StatutEmprunt.EN_RETARD);
                    empruntRepository.save(emp2);
                }
            }
        }
    }

    private void creerOuvrageAvecExemplaires(String isbn, String titre, String auteur, String categorie, int nb) {
        Ouvrage ouvrage = new Ouvrage();
        ouvrage.setIsbn(isbn);
        ouvrage.setTitre(titre);
        ouvrage.setAuteur(auteur);
        ouvrage.setCategorie(categorie);
        ouvrage.setNombreExemplaires(nb);
        Ouvrage sauvegarde = ouvrageRepository.save(ouvrage);

        for (int i = 1; i <= nb; i++) {
            Exemplaire ex = new Exemplaire();
            ex.setOuvrage(sauvegarde);
            ex.setStatut(StatutExemplaire.DISPONIBLE);
            ex.setCodeExemplaire("EX-" + String.format("%03d", sauvegarde.getId()) + "-" + i);
            exemplaireRepository.save(ex);
        }
    }
}
