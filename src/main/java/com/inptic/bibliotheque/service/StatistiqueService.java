package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.StatutExemplaire;
import com.inptic.bibliotheque.entity.StatutPenalite;
import com.inptic.bibliotheque.entity.StatutReservation;
import com.inptic.bibliotheque.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class StatistiqueService {

    private final OuvrageRepository ouvrageRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final LecteurRepository lecteurRepository;
    private final EmpruntRepository empruntRepository;
    private final PenaliteRepository penaliteRepository;
    private final ReservationRepository reservationRepository;

    public StatistiqueService(
            OuvrageRepository ouvrageRepository,
            ExemplaireRepository exemplaireRepository,
            LecteurRepository lecteurRepository,
            EmpruntRepository empruntRepository,
            PenaliteRepository penaliteRepository,
            ReservationRepository reservationRepository) {
        this.ouvrageRepository = ouvrageRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.lecteurRepository = lecteurRepository;
        this.empruntRepository = empruntRepository;
        this.penaliteRepository = penaliteRepository;
        this.reservationRepository = reservationRepository;
    }

    public long totalOuvrages() {
        return ouvrageRepository.count();
    }

    public long exemplairesDisponibles() {
        return exemplaireRepository.countByStatut(StatutExemplaire.DISPONIBLE);
    }

    public long totalLecteurs() {
        return lecteurRepository.count();
    }

    public long empruntsEnCours() {
        return empruntRepository.countByDateRetourEffectiveIsNull();
    }

    public long empruntsEnRetard() {
        return empruntRepository.countByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate.now());
    }

    public long penalitesImpayees() {
        return penaliteRepository.countByStatut(StatutPenalite.IMPAYEE);
    }

    public long reservationsEnAttente() {
        return reservationRepository.countByStatut(StatutReservation.EN_ATTENTE);
    }

    public List<Object[]> ouvragesLesPlusEmpruntes(int limite) {
        return empruntRepository.findOuvragesLesPlusEmpruntes(PageRequest.of(0, limite));
    }
}
