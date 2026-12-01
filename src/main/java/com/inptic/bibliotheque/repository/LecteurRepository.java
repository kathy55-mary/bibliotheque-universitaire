package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Lecteur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface LecteurRepository extends JpaRepository<Lecteur, Long> {

    boolean existsByNumeroCarte(String numeroCarte);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    Optional<Lecteur> findByUtilisateurUsername(String username);

    @Query("SELECT l FROM Lecteur l WHERE " +
           "(:motCle IS NULL OR :motCle = '' OR " +
           "LOWER(l.nom) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
           "LOWER(l.prenom) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
           "LOWER(l.numeroCarte) LIKE LOWER(CONCAT('%', :motCle, '%')) OR " +
           "LOWER(l.filiere) LIKE LOWER(CONCAT('%', :motCle, '%')))")
    Page<Lecteur> rechercher(@Param("motCle") String motCle, Pageable pageable);
}
