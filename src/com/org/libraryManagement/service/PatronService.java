package com.org.libraryManagement.service;

import com.org.libraryManagement.entity.LoanRecord;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.repository.PatronRepository;
import com.org.libraryManagement.utils.InputValidator;

import java.util.List;

public class PatronService {
    private final PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = InputValidator.requireNonNull(patronRepository, "patronRepository");
    }

    public void registerPatron(Patron patron) {
        InputValidator.requireNonNull(patron, "patron");
        patronRepository.save(patron);
    }

    public void addPreferredGenre(String patronId, String genre) {
        Patron patron = getPatron(patronId);
        patron.addPreferredGenre(genre);
        patronRepository.save(patron);
    }

    public void addPreferredAuthor(String patronId, String author) {
        Patron patron = getPatron(patronId);
        patron.addPreferredAuthor(author);
        patronRepository.save(patron);
    }

    public List<LoanRecord> getBorrowingHistory(String patronId) {
        return getPatron(patronId).getBorrowingHistory();
    }

    public Patron getPatron(String patronId) {
        String validId = InputValidator.requireNonBlank(patronId, "patronId");
        return patronRepository.findById(validId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown patronId: " + validId));
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }
}