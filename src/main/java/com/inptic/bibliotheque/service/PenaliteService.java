package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.Penalite;
import com.inptic.bibliotheque.entity.StatutPenalite;
import com.inptic.bibliotheque.exception.MetierException;
import com.inptic.bibliotheque.exception.RessourceIntrouvableException;
import com.inptic.bibliotheque.repository.PenaliteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class PenaliteService {

    private final PenaliteRepository penaliteRepository;
    private final JournalService journalService;

    public PenaliteService(PenaliteRepository penaliteRepository, JournalService journalService) {
        this.penaliteRepository = penaliteRepository;
        this.journalService = journalService;
    }

    public List<Penalite> listerToutes() {
        return penaliteRepository.findAllByOrderByDateCreationDesc();
    }

    public List<Penalite> listerParLecteur(Long lecteurId) {
        return penaliteRepository.findByLecteurIdOrderByDateCreationDesc(lecteurId);
    }

    @Transactional
    public void payer(Long id) {
        Penalite penalite = penaliteRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Penalite introuvable."));
        if (penalite.getStatut() == StatutPenalite.PAYEE) {
            throw new MetierException("Cette penalite est deja payee.");
        }
        penalite.setStatut(StatutPenalite.PAYEE);
        penalite.setDatePaiement(LocalDate.now());
        penaliteRepository.save(penalite);
        journalService.enregistrer("Paiement de la penalite #" + id + " (" + penalite.getMontant() + " FCFA) par " + penalite.getLecteur().getNomComplet());
    }
}
