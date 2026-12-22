package com.org.libraryManagement.entity;

import com.org.libraryManagement.utils.InputValidator;

import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {
    private final String reservationId;
    private final String isbn;
    private final String patronId;
    private final String branchId;
    private final LocalDateTime reservedAt;
    private boolean fulfilled;

    public Reservation(String reservationId,
                       String isbn,
                       String patronId,
                       String branchId,
                       LocalDateTime reservedAt) {
        this.reservationId = InputValidator.requireNonBlank(reservationId, "reservationId");
        this.isbn = InputValidator.requireNonBlank(isbn, "isbn");
        this.patronId = InputValidator.requireNonBlank(patronId, "patronId");
        this.branchId = InputValidator.requireNonBlank(branchId, "branchId");
        this.reservedAt = InputValidator.requireNonNull(reservedAt, "reservedAt");
        this.fulfilled = false;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getBranchId() {
        return branchId;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public boolean isFulfilled() {
        return fulfilled;
    }

    public void markFulfilled() {
        this.fulfilled = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation that)) return false;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }
}