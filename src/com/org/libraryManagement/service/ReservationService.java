package com.org.libraryManagement.service;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.entity.Reservation;
import com.org.libraryManagement.exception.BookNotFoundException;
import com.org.libraryManagement.exception.BookUnavailableException;
import com.org.libraryManagement.pattern.AvailabilityObserver;
import com.org.libraryManagement.repository.BookCopyRepository;
import com.org.libraryManagement.repository.BookRepository;
import com.org.libraryManagement.repository.BranchRepository;
import com.org.libraryManagement.repository.PatronRepository;
import com.org.libraryManagement.utils.InputValidator;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;

public class ReservationService {
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final PatronRepository patronRepository;
    private final BranchRepository branchRepository;
    private final Map<String, Queue<Reservation>> waitlistsByIsbn = new HashMap<>();
    private final List<AvailabilityObserver> observers = new ArrayList<>();

    public ReservationService(BookRepository bookRepository,
                              BookCopyRepository copyRepository,
                              PatronRepository patronRepository,
                              BranchRepository branchRepository) {
        this.bookRepository = InputValidator.requireNonNull(bookRepository, "bookRepository");
        this.copyRepository = InputValidator.requireNonNull(copyRepository, "copyRepository");
        this.patronRepository = InputValidator.requireNonNull(patronRepository, "patronRepository");
        this.branchRepository = InputValidator.requireNonNull(branchRepository, "branchRepository");
    }

    public void addObserver(AvailabilityObserver observer) {
        observers.add(InputValidator.requireNonNull(observer, "observer"));
    }

    public void removeObserver(AvailabilityObserver observer) {
        observers.remove(observer);
    }

    public Reservation placeReservation(String isbn, String patronId, String branchId) {
        String validIsbn = InputValidator.requireNonBlank(isbn, "isbn");
        String validPatronId = InputValidator.requireNonBlank(patronId, "patronId");
        String validBranchId = InputValidator.requireNonBlank(branchId, "branchId");

        if (!bookRepository.existsByIsbn(validIsbn)) {
            throw new BookNotFoundException("Book not found for ISBN: " + validIsbn);
        }
        if (!patronRepository.existsById(validPatronId)) {
            throw new IllegalArgumentException("Unknown patronId: " + validPatronId);
        }
        if (!branchRepository.existsById(validBranchId)) {
            throw new IllegalArgumentException("Unknown branchId: " + validBranchId);
        }

        List<BookCopy> copies = copyRepository.findByIsbn(validIsbn);
        if (copies.isEmpty()) {
            throw new BookNotFoundException("No physical copies registered for ISBN: " + validIsbn);
        }
        boolean anyAvailableNow = copies.stream()
                .anyMatch(copy -> copy.getStatus() == BookCopyStatus.AVAILABLE);
        if (anyAvailableNow) {
            throw new BookUnavailableException(
                    "At least one copy of ISBN " + validIsbn + " is currently AVAILABLE; borrow directly instead");
        }

        Queue<Reservation> queue = waitlistsByIsbn.computeIfAbsent(validIsbn, k -> new ArrayDeque<>());
        boolean alreadyQueued = queue.stream().anyMatch(r -> r.getPatronId().equals(validPatronId));
        if (alreadyQueued) {
            throw new IllegalStateException("Patron " + validPatronId + " already has an active reservation for " + validIsbn);
        }

        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(
                reservationId, validIsbn, validPatronId, validBranchId, LocalDateTime.now());
        queue.offer(reservation);

        return reservation;
    }

    public boolean hasPendingReservations(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        Queue<Reservation> queue = waitlistsByIsbn.get(isbn.trim());
        return queue != null && !queue.isEmpty();
    }

    public Optional<Reservation> peekNextReservation(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return Optional.empty();
        }
        Queue<Reservation> queue = waitlistsByIsbn.get(isbn.trim());
        return queue == null ? Optional.empty() : Optional.ofNullable(queue.peek());
    }

    public Optional<Reservation> fulfillNextReservation(BookCopy returnedCopy) {
        InputValidator.requireNonNull(returnedCopy, "returnedCopy");
        Queue<Reservation> queue = waitlistsByIsbn.get(returnedCopy.getIsbn());
        if (queue == null || queue.isEmpty()) {
            return Optional.empty();
        }

        Reservation next = queue.poll();
        next.markFulfilled();

        Book book = bookRepository.findByIsbn(returnedCopy.getIsbn())
                .orElseThrow(() -> new BookNotFoundException("Book not found for ISBN: " + returnedCopy.getIsbn()));
        Patron patron = patronRepository.findById(next.getPatronId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown patronId: " + next.getPatronId()));

        for (AvailabilityObserver observer : observers) {
            observer.onBookAvailable(book, returnedCopy, patron);
        }
        return Optional.of(next);
    }
}