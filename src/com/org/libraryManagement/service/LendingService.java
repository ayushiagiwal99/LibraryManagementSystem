package com.org.libraryManagement.service;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.LoanRecord;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.entity.Reservation;
import com.org.libraryManagement.exception.BookNotFoundException;
import com.org.libraryManagement.exception.BookUnavailableException;
import com.org.libraryManagement.repository.BookCopyRepository;
import com.org.libraryManagement.repository.PatronRepository;
import com.org.libraryManagement.utils.InputValidator;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class LendingService {
    private final BookCopyRepository copyRepository;
    private final PatronRepository patronRepository;
    private final ReservationService reservationService;
    private final Map<String, LoanRecord> activeLoansByCopyId = new HashMap<>();
    private final Map<String, String> reservedForPatronByCopyId = new HashMap<>();
    private final int defaultLoanDays;

    public LendingService(BookCopyRepository copyRepository,
                          PatronRepository patronRepository,
                          ReservationService reservationService,
                          int defaultLoanDays) {
        this.copyRepository = InputValidator.requireNonNull(copyRepository, "copyRepository");
        this.patronRepository = InputValidator.requireNonNull(patronRepository, "patronRepository");
        this.reservationService = InputValidator.requireNonNull(reservationService, "reservationService");
        if (defaultLoanDays <= 0) {
            throw new IllegalArgumentException("defaultLoanDays must be positive");
        }
        this.defaultLoanDays = defaultLoanDays;
    }

    public LoanRecord checkoutCopy(String copyId, String patronId, LocalDate checkoutDate) {
        String validCopyId = InputValidator.requireNonBlank(copyId, "copyId");
        String validPatronId = InputValidator.requireNonBlank(patronId, "patronId");
        LocalDate validCheckoutDate = InputValidator.requireNonNull(checkoutDate, "checkoutDate");

        BookCopy copy = copyRepository.findByCopyId(validCopyId)
                .orElseThrow(() -> new BookNotFoundException("Copy not found: " + validCopyId));
        Patron patron = patronRepository.findById(validPatronId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown patronId: " + validPatronId));

        if (copy.getStatus() == BookCopyStatus.RESERVED) {
            String holderId = reservedForPatronByCopyId.get(validCopyId);
            if (holderId != null && !holderId.equals(validPatronId)) {
                throw new BookUnavailableException("Copy " + validCopyId + " is reserved for another patron");
            }
            reservedForPatronByCopyId.remove(validCopyId);
        } else if (copy.getStatus() != BookCopyStatus.AVAILABLE) {
            throw new BookUnavailableException(
                    "Copy " + validCopyId + " is unavailable for checkout (" + copy.getStatus() + ")");
        }

        copy.markBorrowed(validPatronId);
        copyRepository.save(copy);

        LoanRecord record = new LoanRecord(
                copy.getCopyId(),
                copy.getIsbn(),
                patron.getId(),
                copy.getBranchId(),
                validCheckoutDate,
                validCheckoutDate.plusDays(defaultLoanDays)
        );
        patron.addLoanRecord(record);
        patronRepository.save(patron);
        activeLoansByCopyId.put(copy.getCopyId(), record);

        return record;
    }

    public LoanRecord returnCopy(String copyId, LocalDate returnDate) {
        String validCopyId = InputValidator.requireNonBlank(copyId, "copyId");
        LocalDate validReturnDate = InputValidator.requireNonNull(returnDate, "returnDate");

        BookCopy copy = copyRepository.findByCopyId(validCopyId)
                .orElseThrow(() -> new BookNotFoundException("Copy not found: " + validCopyId));

        LoanRecord activeLoan = activeLoansByCopyId.remove(validCopyId);
        if (activeLoan == null || copy.getStatus() != BookCopyStatus.BORROWED) {
            throw new IllegalStateException("Copy " + validCopyId + " is not currently borrowed");
        }

        activeLoan.markReturned(validReturnDate);

        Optional<Reservation> fulfilled = reservationService.fulfillNextReservation(copy);
        if (fulfilled.isPresent()) {
            copy.markReturned(BookCopyStatus.RESERVED);
            reservedForPatronByCopyId.put(copy.getCopyId(), fulfilled.get().getPatronId());
        } else {
            copy.markReturned(BookCopyStatus.AVAILABLE);
        }
        copyRepository.save(copy);

        return activeLoan;
    }
}