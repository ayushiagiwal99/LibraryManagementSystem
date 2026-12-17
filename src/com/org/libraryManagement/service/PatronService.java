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

    public Patron addPatron(String name, String email, String phoneNumber) {
        Patron patron = new Patron(name, email, phoneNumber);
        patronRepository.save(patron);
        return patron;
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

    public void removePreferredGenre(String patronId, String genre) {
        Patron patron = getPatron(patronId);
        String normalizedGenre = InputValidator.requireNonBlank(genre, "genre").trim();
        boolean removed = patron.removePreferredGenre(normalizedGenre);
        if (removed) {
            patronRepository.save(patron);
            System.out.printf("Removed preferred genre='%s' for patronId=%s%n", normalizedGenre, patron.getId());
        } else {
            System.out.printf("Preferred genre='%s' not found for patronId=%s%n", normalizedGenre, patron.getId());
        }
    }

    public void removePreferredAuthor(String patronId, String author) {
        Patron patron = getPatron(patronId);
        String normalizedAuthor = InputValidator.requireNonBlank(author, "author").trim();
        boolean removed = patron.removePreferredAuthor(normalizedAuthor);
        if (removed) {
            patronRepository.save(patron);
            System.out.printf("Removed preferred author='%s' for patronId=%s%n", normalizedAuthor, patron.getId());
        } else {
            System.out.printf("Preferred author='%s' not found for patronId=%s%n", normalizedAuthor, patron.getId());
        }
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

    public void updatePatronEmail(String patronId, String email) {
        Patron patron = getPatron(patronId);
        patron.setEmailAddress(email);
        patronRepository.save(patron);
    }

    public void updatePatronPhoneNumber(String patronId, String phoneNumber) {
        Patron patron = getPatron(patronId);
        patron.setMobileNo(phoneNumber);
        patronRepository.save(patron);
    }

    public void updatePatronContactInfo(String patronId, String email, String phoneNumber) {
        Patron patron = getPatron(patronId);
        patron.setEmailAddress(email);
        patron.setMobileNo(phoneNumber);
        patronRepository.save(patron);
    }
}