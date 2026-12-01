package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Penalite;
import com.inptic.bibliotheque.entity.StatutPenalite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PenaliteRepository extends JpaRepository<Penalite, Long> {
    boolean existsByLecteurIdAndStatut(Long lecteurId, StatutPenalite statut);
    long countByStatut(StatutPenalite statut);
    List<Penalite> findAllByOrderByDateCreationDesc();
    List<Penalite> findByLecteurIdOrderByDateCreationDesc(Long lecteurId);
}
