package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Ouvrage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OuvrageRepository extends JpaRepository<Ouvrage, Long> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    @Query("SELECT o FROM Ouvrage o WHERE " +
           "(:titre IS NULL OR :titre = '' OR LOWER(o.titre) LIKE LOWER(CONCAT('%', :titre, '%'))) AND " +
           "(:auteur IS NULL OR :auteur = '' OR LOWER(o.auteur) LIKE LOWER(CONCAT('%', :auteur, '%'))) AND " +
           "(:categorie IS NULL OR :categorie = '' OR LOWER(o.categorie) = LOWER(:categorie))")
    Page<Ouvrage> rechercherMulticriteres(
            @Param("titre") String titre,
            @Param("auteur") String auteur,
            @Param("categorie") String categorie,
            Pageable pageable);

    @Query("SELECT DISTINCT o.categorie FROM Ouvrage o ORDER BY o.categorie ASC")
    List<String> findAllCategories();
}
