package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.*;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.repository.ExemplaireRepository;
import com.inptic.bibliotheque.repository.LecteurRepository;
import com.inptic.bibliotheque.repository.OuvrageRepository;
import com.inptic.bibliotheque.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private LecteurRepository lecteurRepository;

    @Mock
    private OuvrageRepository ouvrageRepository;

    @Mock
    private ExemplaireRepository exemplaireRepository;

    @Mock
    private JournalService journalService;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void reserver_DoitRefuserSiOuvrageDisponible() {
        Lecteur lecteur = new Lecteur();
        lecteur.setId(1L);
        Ouvrage ouvrage = new Ouvrage();
        ouvrage.setId(2L);

        when(lecteurRepository.findById(1L)).thenReturn(Optional.of(lecteur));
        when(ouvrageRepository.findById(2L)).thenReturn(Optional.of(ouvrage));
        when(exemplaireRepository.countByOuvrageIdAndStatut(2L, StatutExemplaire.DISPONIBLE)).thenReturn(1L);

        assertThrows(MetierException.class, () -> reservationService.reserver(1L, 2L));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserver_DoitReussirSiAucunExemplaireDisponible() {
        Lecteur lecteur = new Lecteur();
        lecteur.setId(1L);
        lecteur.setNom("Ndong");
        lecteur.setPrenom("Kevin");
        Ouvrage ouvrage = new Ouvrage();
        ouvrage.setId(2L);
        ouvrage.setTitre("Design Patterns");

        when(lecteurRepository.findById(1L)).thenReturn(Optional.of(lecteur));
        when(ouvrageRepository.findById(2L)).thenReturn(Optional.of(ouvrage));
        when(exemplaireRepository.countByOuvrageIdAndStatut(2L, StatutExemplaire.DISPONIBLE)).thenReturn(0L);
        when(reservationRepository.existsByLecteurIdAndOuvrageIdAndStatut(1L, 2L, StatutReservation.EN_ATTENTE))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation resultat = reservationService.reserver(1L, 2L);

        assertNotNull(resultat);
        assertEquals(StatutReservation.EN_ATTENTE, resultat.getStatut());
        verify(journalService).enregistrer(anyString());
    }
}
