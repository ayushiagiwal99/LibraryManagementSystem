package com.org.libraryManagement.entity;

import com.org.libraryManagement.constants.Constants;
import com.org.libraryManagement.utils.IdGenerator;
import com.org.libraryManagement.utils.InputValidator;

import java.time.LocalDate;
import java.util.Objects;

public class LoanRecord {
    private final String loanId;
    private final String copyId;
    private final String isbn;
    private final String patronId;
    private final String branchId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(String copyId,
                      String isbn,
                      String patronId,
                      String branchId,
                      LocalDate checkoutDate,
                      LocalDate dueDate) {
        this.copyId = InputValidator.requireNonBlank(copyId, "copyId");
        this.isbn = InputValidator.requireNonBlank(isbn, "isbn");
        this.patronId = InputValidator.requireNonBlank(patronId, "patronId");
        this.branchId = InputValidator.requireNonBlank(branchId, "branchId");
        this.checkoutDate = InputValidator.requireNonNull(checkoutDate, "checkoutDate");
        this.dueDate = InputValidator.requireNonNull(dueDate, "dueDate");
        if (this.dueDate.isBefore(this.checkoutDate)) {
            throw new IllegalArgumentException("dueDate cannot be before checkoutDate");
        }
        this.returnDate = null;
        this.loanId = IdGenerator.getInstance().nextId(Constants.LOAN_PREFIX);
    }

    public String getLoanId() {
        return loanId;
    }

    public String getCopyId() {
        return copyId;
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

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue(LocalDate asOfDate) {
        InputValidator.requireNonNull(asOfDate, "asOfDate");
        return returnDate == null && asOfDate.isAfter(dueDate);
    }

    public void markReturned(LocalDate returnDate) {
        LocalDate validReturnDate = InputValidator.requireNonNull(returnDate, "returnDate");
        if (this.returnDate != null) {
            throw new IllegalStateException("Loan " + loanId + " is already marked returned");
        }
        if (validReturnDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("returnDate cannot be before checkoutDate");
        }
        this.returnDate = validReturnDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LoanRecord that)) return false;
        return Objects.equals(loanId, that.loanId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId);
    }

    @Override
    public String toString() {
        return "LoanRecord{" +
                "loanId='" + loanId + '\'' +
                ", copyId='" + copyId + '\'' +
                ", isbn='" + isbn + '\'' +
                ", patronId='" + patronId + '\'' +
                ", branchId='" + branchId + '\'' +
                ", checkoutDate=" + checkoutDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                '}';
    }
}