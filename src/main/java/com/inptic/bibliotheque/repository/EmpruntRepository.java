package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Emprunt;
import com.inptic.bibliotheque.entity.StatutEmprunt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    long countByLecteurIdAndDateRetourEffectiveIsNull(Long lecteurId);

    long countByDateRetourEffectiveIsNull();

    long countByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date);

    List<Emprunt> findByLecteurIdOrderByDateEmpruntDesc(Long lecteurId);

    @Query("SELECT e FROM Emprunt e WHERE (:statut IS NULL OR e.statut = :statut)")
    Page<Emprunt> findByStatutOptionnel(@Param("statut") StatutEmprunt statut, Pageable pageable);

    @Query("SELECT e.exemplaire.ouvrage.titre, e.exemplaire.ouvrage.auteur, COUNT(e) " +
           "FROM Emprunt e GROUP BY e.exemplaire.ouvrage.id, e.exemplaire.ouvrage.titre, e.exemplaire.ouvrage.auteur " +
           "ORDER BY COUNT(e) DESC")
    List<Object[]> findOuvragesLesPlusEmpruntes(Pageable pageable);

    boolean existsByExemplaireOuvrageIdAndDateRetourEffectiveIsNull(Long ouvrageId);

    boolean existsByLecteurIdAndDateRetourEffectiveIsNull(Long lecteurId);
}
