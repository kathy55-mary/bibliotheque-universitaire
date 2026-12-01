CREATE DATABASE IF NOT EXISTS bibliotheque_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bibliotheque_db;

CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(150) NOT NULL,
    role VARCHAR(30) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS parametre_bibliotheque (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    duree_pret_jours INT NOT NULL,
    max_emprunts_simultanes INT NOT NULL,
    montant_penalite_par_jour INT NOT NULL
);

CREATE TABLE IF NOT EXISTS ouvrage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(30) NOT NULL UNIQUE,
    titre VARCHAR(200) NOT NULL,
    auteur VARCHAR(150) NOT NULL,
    categorie VARCHAR(100) NOT NULL,
    nombre_exemplaires INT NOT NULL
);

CREATE TABLE IF NOT EXISTS exemplaire (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code_exemplaire VARCHAR(60) NOT NULL UNIQUE,
    statut VARCHAR(30) NOT NULL,
    ouvrage_id BIGINT NOT NULL,
    CONSTRAINT fk_exemplaire_ouvrage FOREIGN KEY (ouvrage_id) REFERENCES ouvrage(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lecteur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_carte VARCHAR(50) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(30),
    filiere VARCHAR(100) NOT NULL,
    date_inscription DATE NOT NULL,
    utilisateur_id BIGINT UNIQUE,
    CONSTRAINT fk_lecteur_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS emprunt (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lecteur_id BIGINT NOT NULL,
    exemplaire_id BIGINT NOT NULL,
    date_emprunt DATE NOT NULL,
    date_retour_prevue DATE NOT NULL,
    date_retour_effective DATE,
    statut VARCHAR(30) NOT NULL,
    CONSTRAINT fk_emprunt_lecteur FOREIGN KEY (lecteur_id) REFERENCES lecteur(id),
    CONSTRAINT fk_emprunt_exemplaire FOREIGN KEY (exemplaire_id) REFERENCES exemplaire(id)
);

CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lecteur_id BIGINT NOT NULL,
    ouvrage_id BIGINT NOT NULL,
    date_reservation DATETIME NOT NULL,
    statut VARCHAR(30) NOT NULL,
    CONSTRAINT fk_reservation_lecteur FOREIGN KEY (lecteur_id) REFERENCES lecteur(id),
    CONSTRAINT fk_reservation_ouvrage FOREIGN KEY (ouvrage_id) REFERENCES ouvrage(id)
);

CREATE TABLE IF NOT EXISTS penalite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    emprunt_id BIGINT NOT NULL UNIQUE,
    lecteur_id BIGINT NOT NULL,
    jours_retard INT NOT NULL,
    montant INT NOT NULL,
    statut VARCHAR(30) NOT NULL,
    date_creation DATE NOT NULL,
    date_paiement DATE,
    CONSTRAINT fk_penalite_emprunt FOREIGN KEY (emprunt_id) REFERENCES emprunt(id),
    CONSTRAINT fk_penalite_lecteur FOREIGN KEY (lecteur_id) REFERENCES lecteur(id)
);

CREATE TABLE IF NOT EXISTS journal_action (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auteur VARCHAR(100) NOT NULL,
    action VARCHAR(500) NOT NULL,
    date_action DATETIME NOT NULL
);

INSERT INTO parametre_bibliotheque (id, duree_pret_jours, max_emprunts_simultanes, montant_penalite_par_jour)
VALUES (1, 14, 3, 500)
ON DUPLICATE KEY UPDATE duree_pret_jours = VALUES(duree_pret_jours);

INSERT INTO ouvrage (isbn, titre, auteur, categorie, nombre_exemplaires) VALUES
('978-2-10-081234-1', 'Programmation Java et Spring Boot', 'Jean-Marc Doudoux', 'Informatique', 3),
('978-2-212-67890-2', 'Bases de donnees relationnelles et SQL', 'Laurent Audibert', 'Informatique', 2),
('978-2-7440-7512-4', 'Architecture logicielle et Design Patterns', 'Robert C. Martin', 'Genie Logiciel', 1),
('978-2-10-079845-3', 'Reseaux informatiques et protocoles TCP/IP', 'Andrew Tanenbaum', 'Reseaux', 2),
('978-2-07-036822-8', 'Analyse mathematique pour l ingenieur', 'Walter Rudin', 'Mathematiques', 2),
('978-2-212-55110-5', 'Securite des applications web', 'Olivier Leveque', 'Cybersecurite', 1);

INSERT INTO exemplaire (code_exemplaire, statut, ouvrage_id) VALUES
('EX-001-1', 'DISPONIBLE', 1),
('EX-001-2', 'DISPONIBLE', 1),
('EX-001-3', 'EMPRUNTE', 1),
('EX-002-1', 'DISPONIBLE', 2),
('EX-002-2', 'DISPONIBLE', 2),
('EX-003-1', 'EMPRUNTE', 3),
('EX-004-1', 'DISPONIBLE', 4),
('EX-004-2', 'DISPONIBLE', 4),
('EX-005-1', 'DISPONIBLE', 5),
('EX-005-2', 'DISPONIBLE', 5),
('EX-006-1', 'DISPONIBLE', 6);
