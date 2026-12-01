# Gestion d'une bibliothèque universitaire (Thème 2)

Application web Spring Boot 3.x pour la gestion d'une bibliothèque universitaire : catalogue des ouvrages, exemplaires, lecteurs, emprunts, retours, pénalités de retard, réservations et suivi statistique.

## Prérequis

- Java 17 ou supérieur
- Maven 3.8+
- MySQL 8.x

## Installation et démarrage

1. Créer la base de données et les données initiales dans MySQL :

```bash
mysql -u root -p < sql/bibliotheque.sql
```

2. Configurer les variables d'environnement de connexion MySQL si nécessaire :

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=bibliotheque_db
export DB_USER=root
export DB_PASSWORD=votre_mot_de_passe
```

3. Démarrer l'application avec une seule commande :

```bash
mvn spring-boot:run
```

4. Ouvrir `http://localhost:8080` dans le navigateur.

## Comptes de test

Le mot de passe par défaut des comptes de démonstration est `inptic2026` (modifiable via la variable d'environnement `DEMO_PASSWORD`).

| Rôle | Identifiant | Mot de passe |
| :--- | :--- | :--- |
| Administrateur | `admin` | `inptic2026` |
| Bibliothécaire | `bibliothecaire` | `inptic2026` |
| Étudiant 1 | `etudiant1` | `inptic2026` |
| Étudiant 2 | `etudiant2` | `inptic2026` |

## Tests unitaires

Exécuter les tests JUnit 5 / Mockito de la couche service :

```bash
mvn test
```
