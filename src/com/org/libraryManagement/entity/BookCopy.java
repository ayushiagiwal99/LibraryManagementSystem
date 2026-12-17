package com.org.libraryManagement.entity;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.constants.Constants;
import com.org.libraryManagement.utils.IdGenerator;
import com.org.libraryManagement.utils.InputValidator;

import java.util.Objects;

public class BookCopy {
    private final String copyId;
    private final String isbn;
    private String branchId;
    private BookCopyStatus status;
    private String patronId;

    public BookCopy(String isbn, String branchId) {
        this.isbn = InputValidator.requireNonBlank(isbn, "isbn");
        this.branchId = InputValidator.requireNonBlank(branchId, "branchId");
        this.copyId = IdGenerator.getInstance().nextId(Constants.COPY_PREFIX);
        this.status = BookCopyStatus.AVAILABLE;
        this.patronId = null;
    }

    public String getCopyId() {
        return copyId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = InputValidator.requireNonBlank(branchId, "branchId");
    }

    public BookCopyStatus getStatus() {
        return status;
    }

    public void setStatus(BookCopyStatus status) {
        this.status = InputValidator.requireNonNull(status, "status");
    }

    public String getPatronId() {
        return patronId;
    }

    public void markBorrowed(String patronId) {
        String validPatronId = InputValidator.requireNonBlank(patronId, "patronId");
        if (status != BookCopyStatus.AVAILABLE && status != BookCopyStatus.RESERVED) {
            throw new IllegalStateException("Copy " + copyId + " cannot be borrowed while " + status);
        }
        this.patronId = validPatronId;
        this.status = BookCopyStatus.BORROWED;
    }

    public void markReturned(BookCopyStatus nextStatus) {
        this.patronId = null;
        this.status = InputValidator.requireNonNull(nextStatus, "nextStatus");
    }

    public void markInTransit(String targetBranchId) {
        String validTargetBranchId = InputValidator.requireNonBlank(targetBranchId, "targetBranchId");
        if (status == BookCopyStatus.BORROWED || status == BookCopyStatus.IN_TRANSIT) {
            throw new IllegalStateException("Cannot start transfer for copy " + copyId + " while " + status);
        }
        this.branchId = validTargetBranchId;
        this.status = BookCopyStatus.IN_TRANSIT;
    }

    public void completeTransfer(BookCopyStatus arrivalStatus) {
        InputValidator.requireNonNull(arrivalStatus, "arrivalStatus");
        if (status != BookCopyStatus.IN_TRANSIT) {
            throw new IllegalStateException("Copy " + copyId + " is not IN_TRANSIT");
        }
        if (arrivalStatus == BookCopyStatus.BORROWED || arrivalStatus == BookCopyStatus.IN_TRANSIT) {
            throw new IllegalArgumentException("Invalid arrival status: " + arrivalStatus);
        }
        this.status = arrivalStatus;
    }

    public void markAvailableAtBranch(String currentBranchId) {
        this.branchId = InputValidator.requireNonBlank(currentBranchId, "currentBranchId");
        this.patronId = null;
        this.status = BookCopyStatus.AVAILABLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookCopy bookCopy)) return false;
        return Objects.equals(copyId, bookCopy.copyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(copyId);
    }

    @Override
    public String toString() {
        return "BookCopy{" +
                "copyId='" + copyId + '\'' +
                ", isbn='" + isbn + '\'' +
                ", branchId='" + branchId + '\'' +
                ", status=" + status +
                ", borrowedByPatronId='" + patronId + '\'' +
                '}';
    }
}