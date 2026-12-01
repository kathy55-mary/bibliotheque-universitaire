package com.inptic.bibliotheque.service;

import com.inptic.bibliotheque.entity.JournalAction;
import com.inptic.bibliotheque.repository.JournalActionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class JournalService {

    private final JournalActionRepository journalActionRepository;

    public JournalService(JournalActionRepository journalActionRepository) {
        this.journalActionRepository = journalActionRepository;
    }

    public void enregistrer(String action) {
        String auteur = "systeme";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            auteur = auth.getName();
        }
        JournalAction journal = new JournalAction();
        journal.setAuteur(auteur);
        journal.setAction(action);
        journal.setDateAction(LocalDateTime.now());
        journalActionRepository.save(journal);
    }
}
