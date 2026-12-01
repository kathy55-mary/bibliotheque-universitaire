package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.*;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.ExemplaireRepository;
import com.inptic.bibliotheque.repository.LecteurRepository;
import com.inptic.bibliotheque.repository.OuvrageRepository;
import com.inptic.bibliotheque.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final LecteurRepository lecteurRepository;
    private final OuvrageRepository ouvrageRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final JournalService journalService;

    public ReservationService(
            ReservationRepository reservationRepository,
            LecteurRepository lecteurRepository,
            OuvrageRepository ouvrageRepository,
            ExemplaireRepository exemplaireRepository,
            JournalService journalService) {
        this.reservationRepository = reservationRepository;
        this.lecteurRepository = lecteurRepository;
        this.ouvrageRepository = ouvrageRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.journalService = journalService;
    }

    public List<Reservation> listerToutes() {
        return reservationRepository.findAllByOrderByDateReservationDesc();
    }

    public List<Reservation> listerParLecteur(Long lecteurId) {
        return reservationRepository.findByLecteurIdOrderByDateReservationDesc(lecteurId);
    }

    @Transactional
    public Reservation reserver(Long lecteurId, Long ouvrageId) {
        Lecteur lecteur = lecteurRepository.findById(lecteurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Lecteur introuvable."));
        Ouvrage ouvrage = ouvrageRepository.findById(ouvrageId)
                .orElseThrow(() -> new RessourceIntrouvableException("Ouvrage introuvable."));

        long disponibles = exemplaireRepository.countByOuvrageIdAndStatut(ouvrageId, StatutExemplaire.DISPONIBLE);
        if (disponibles > 0) {
            throw new MetierException("Cet ouvrage possede au moins un exemplaire disponible. La reservation est reservee aux ouvrages indisponibles.");
        }

        if (reservationRepository.existsByLecteurIdAndOuvrageIdAndStatut(lecteurId, ouvrageId, StatutReservation.EN_ATTENTE)) {
            throw new MetierException("Une reservation est deja en attente pour cet ouvrage.");
        }

        Reservation reservation = new Reservation();
        reservation.setLecteur(lecteur);
        reservation.setOuvrage(ouvrage);
        reservation.setDateReservation(LocalDateTime.now());
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        Reservation sauvegarde = reservationRepository.save(reservation);
        journalService.enregistrer("Reservation de '" + ouvrage.getTitre() + "' par " + lecteur.getNomComplet());
        return sauvegarde;
    }

    @Transactional
    public void honorer(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Reservation introuvable."));
        reservation.setStatut(StatutReservation.HONOREE);
        reservationRepository.save(reservation);
        journalService.enregistrer("Reservation #" + id + " marquee comme honoree");
    }

    @Transactional
    public void annuler(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Reservation introuvable."));
        reservation.setStatut(StatutReservation.ANNULEE);
        reservationRepository.save(reservation);
        journalService.enregistrer("Annulation de la reservation #" + id);
    }
}
