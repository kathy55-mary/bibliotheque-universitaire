package com.inptic.bibliotheque.repository;

import com.inptic.bibliotheque.entity.Reservation;
import com.inptic.bibliotheque.entity.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByDateReservationDesc();
    List<Reservation> findByLecteurIdOrderByDateReservationDesc(Long lecteurId);
    boolean existsByLecteurIdAndOuvrageIdAndStatut(Long lecteurId, Long ouvrageId, StatutReservation statut);
    long countByStatut(StatutReservation statut);
}
