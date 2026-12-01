package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.*;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpruntServiceTest {

    @Mock
    private EmpruntRepository empruntRepository;

    @Mock
    private LecteurRepository lecteurRepository;

    @Mock
    private ExemplaireRepository exemplaireRepository;

    @Mock
    private PenaliteRepository penaliteRepository;

    @Mock
    private ParametreBibliothequeRepository parametreRepository;

    @Mock
    private JournalService journalService;

    @InjectMocks
    private EmpruntService empruntService;

    private Lecteur lecteur;
    private Ouvrage ouvrage;
    private Exemplaire exemplaire;
    private ParametreBibliotheque parametre;

    @BeforeEach
    void setUp() {
        lecteur = new Lecteur();
        lecteur.setId(1L);
        lecteur.setNom("Ndong");
        lecteur.setPrenom("Kevin");

        ouvrage = new Ouvrage();
        ouvrage.setId(10L);
        ouvrage.setTitre("Programmation Java");

        exemplaire = new Exemplaire();
        exemplaire.setId(100L);
        exemplaire.setCodeExemplaire("EX-010-1");
        exemplaire.setOuvrage(ouvrage);
        exemplaire.setStatut(StatutExemplaire.DISPONIBLE);

        parametre = new ParametreBibliotheque();
        parametre.setDureePretJours(14);
        parametre.setMaxEmpruntsSimultanes(3);
        parametre.setMontantPenaliteParJour(500);
    }

    @Test
    void enregistrerEmprunt_DoitReussirAvecDuree14Jours() {
        when(lecteurRepository.findById(1L)).thenReturn(Optional.of(lecteur));
        when(penaliteRepository.existsByLecteurIdAndStatut(1L, StatutPenalite.IMPAYEE)).thenReturn(false);
        when(parametreRepository.findAll()).thenReturn(List.of(parametre));
        when(empruntRepository.countByLecteurIdAndDateRetourEffectiveIsNull(1L)).thenReturn(1L);
        when(exemplaireRepository.findFirstByOuvrageIdAndStatut(10L, StatutExemplaire.DISPONIBLE))
                .thenReturn(Optional.of(exemplaire));
        when(empruntRepository.save(any(Emprunt.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprunt resultat = empruntService.enregistrerEmprunt(1L, 10L);

        assertNotNull(resultat);
        assertEquals(LocalDate.now().plusDays(14), resultat.getDateRetourPrevue());
        assertEquals(StatutExemplaire.EMPRUNTE, exemplaire.getStatut());
        verify(journalService).enregistrer(anyString());
    }

    @Test
    void enregistrerEmprunt_DoitRefuserSiPenalitesImpayees() {
        when(lecteurRepository.findById(1L)).thenReturn(Optional.of(lecteur));
        when(penaliteRepository.existsByLecteurIdAndStatut(1L, StatutPenalite.IMPAYEE)).thenReturn(true);

        assertThrows(MetierException.class, () -> empruntService.enregistrerEmprunt(1L, 10L));
        verify(empruntRepository, never()).save(any());
    }

    @Test
    void enregistrerEmprunt_DoitRefuserSiTroisEmpruntsEnCours() {
        when(lecteurRepository.findById(1L)).thenReturn(Optional.of(lecteur));
        when(penaliteRepository.existsByLecteurIdAndStatut(1L, StatutPenalite.IMPAYEE)).thenReturn(false);
        when(parametreRepository.findAll()).thenReturn(List.of(parametre));
        when(empruntRepository.countByLecteurIdAndDateRetourEffectiveIsNull(1L)).thenReturn(3L);

        assertThrows(MetierException.class, () -> empruntService.enregistrerEmprunt(1L, 10L));
        verify(empruntRepository, never()).save(any());
    }

    @Test
    void enregistrerRetour_DoitCalculerPenaliteSiEnRetard() {
        Emprunt emprunt = new Emprunt();
        emprunt.setId(5L);
        emprunt.setLecteur(lecteur);
        emprunt.setExemplaire(exemplaire);
        emprunt.setDateEmprunt(LocalDate.of(2026, 1, 1));
        emprunt.setDateRetourPrevue(LocalDate.of(2026, 1, 15));

        when(empruntRepository.findById(5L)).thenReturn(Optional.of(emprunt));
        when(parametreRepository.findAll()).thenReturn(List.of(parametre));
        when(empruntRepository.save(any(Emprunt.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDate dateRetour = LocalDate.of(2026, 1, 18);
        Emprunt resultat = empruntService.enregistrerRetour(5L, dateRetour);

        assertEquals(StatutEmprunt.RETOURNE, resultat.getStatut());
        assertEquals(StatutExemplaire.DISPONIBLE, exemplaire.getStatut());
        verify(penaliteRepository).save(argThat(p -> p.getJoursRetard() == 3 && p.getMontant() == 1500));
    }

    @Test
    void enregistrerRetour_NeDoitPasCreerPenaliteSiATemps() {
        Emprunt emprunt = new Emprunt();
        emprunt.setId(6L);
        emprunt.setLecteur(lecteur);
        emprunt.setExemplaire(exemplaire);
        emprunt.setDateEmprunt(LocalDate.of(2026, 1, 1));
        emprunt.setDateRetourPrevue(LocalDate.of(2026, 1, 15));

        when(empruntRepository.findById(6L)).thenReturn(Optional.of(emprunt));
        when(empruntRepository.save(any(Emprunt.class))).thenAnswer(inv -> inv.getArgument(0));

        empruntService.enregistrerRetour(6L, LocalDate.of(2026, 1, 15));

        verify(penaliteRepository, never()).save(any());
    }
}
