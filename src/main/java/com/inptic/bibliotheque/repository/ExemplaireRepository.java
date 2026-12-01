package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Exemplaire;
import com.inptic.bibliotheque.entity.StatutExemplaire;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {
    List<Exemplaire> findByOuvrageId(Long ouvrageId);
    List<Exemplaire> findByStatut(StatutExemplaire statut);
    Optional<Exemplaire> findFirstByOuvrageIdAndStatut(Long ouvrageId, StatutExemplaire statut);
    long countByOuvrageIdAndStatut(Long ouvrageId, StatutExemplaire statut);
    long countByStatut(StatutExemplaire statut);
}
