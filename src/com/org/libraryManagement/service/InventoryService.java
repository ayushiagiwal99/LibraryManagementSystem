package com.org.libraryManagement.service;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.Branch;
import com.org.libraryManagement.exception.BookNotFoundException;
import com.org.libraryManagement.exception.BookUnavailableException;
import com.org.libraryManagement.pattern.SearchStrategy;
import com.org.libraryManagement.repository.BookCopyRepository;
import com.org.libraryManagement.repository.BookRepository;
import com.org.libraryManagement.repository.BranchRepository;
import com.org.libraryManagement.utils.InputValidator;

import java.util.Collection;
import java.util.List;

public class InventoryService {
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final BranchRepository branchRepository;

    public InventoryService(BookRepository bookRepository,
                            BookCopyRepository copyRepository,
                            BranchRepository branchRepository) {
        this.bookRepository = InputValidator.requireNonNull(bookRepository, "bookRepository");
        this.copyRepository = InputValidator.requireNonNull(copyRepository, "copyRepository");
        this.branchRepository = InputValidator.requireNonNull(branchRepository, "branchRepository");
    }

    public void addBranch(Branch branch) {
        InputValidator.requireNonNull(branch, "branch");
        branchRepository.save(branch);
    }

    public void addBook(Book book) {
        InputValidator.requireNonNull(book, "book");
        bookRepository.save(book);
    }

    public void removeBook(String isbn) {
        String validIsbn = InputValidator.requireNonBlank(isbn, "isbn");
        boolean hasBorrowedCopies = copyRepository.findByIsbn(validIsbn).stream()
                .anyMatch(copy -> copy.getStatus() == BookCopyStatus.BORROWED);
        if (hasBorrowedCopies) {
            throw new BookUnavailableException("Cannot remove book with active borrowed copies: " + validIsbn);
        }
        if (!bookRepository.deleteByIsbn(validIsbn)) {
            throw new BookNotFoundException("Book not found for ISBN: " + validIsbn);
        }
        for (BookCopy copy : copyRepository.findByIsbn(validIsbn)) {
            copyRepository.deleteByCopyId(copy.getCopyId());
        }
    }

    public void updateBook(String isbn,
                           String title,
                           Collection<String> authors,
                           int publicationYear) {
        String validIsbn = InputValidator.requireNonBlank(isbn, "isbn");
        Book book = bookRepository.findByIsbn(validIsbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found for ISBN: " + validIsbn));
        book.updateMetadata(title, authors, publicationYear);
        bookRepository.save(book);
    }

    public List<Book> searchBooks(SearchStrategy strategy, String query) {
        InputValidator.requireNonNull(strategy, "strategy");
        return strategy.search(bookRepository.findAll(), query);
    }

    public void addBookCopy(BookCopy copy) {
        InputValidator.requireNonNull(copy, "copy");
        if (!bookRepository.existsByIsbn(copy.getIsbn())) {
            throw new BookNotFoundException("Cannot add copy for unknown ISBN: " + copy.getIsbn());
        }
        if (!branchRepository.existsById(copy.getBranchId())) {
            throw new IllegalArgumentException("Unknown branchId: " + copy.getBranchId());
        }
        copyRepository.save(copy);
    }

    public List<BookCopy> getAvailableCopies() {
        return copyRepository.findByStatus(BookCopyStatus.AVAILABLE);
    }

    public List<BookCopy> getBorrowedCopies() {
        return copyRepository.findByStatus(BookCopyStatus.BORROWED);
    }

    public List<BookCopy> getCopiesAtBranch(String branchId) {
        String validBranchId = InputValidator.requireNonBlank(branchId, "branchId");
        if (!branchRepository.existsById(validBranchId)) {
            throw new IllegalArgumentException("Unknown branchId: " + validBranchId);
        }
        return copyRepository.findByBranchId(validBranchId);
    }

    public void startBranchTransfer(String copyId, String targetBranchId) {
        String validCopyId = InputValidator.requireNonBlank(copyId, "copyId");
        String validTargetBranchId = InputValidator.requireNonBlank(targetBranchId, "targetBranchId");

        BookCopy copy = copyRepository.findByCopyId(validCopyId)
                .orElseThrow(() -> new BookNotFoundException("Copy not found: " + validCopyId));
        if (!branchRepository.existsById(validTargetBranchId)) {
            throw new IllegalArgumentException("Unknown target branchId: " + validTargetBranchId);
        }
        if (copy.getStatus() == BookCopyStatus.BORROWED || copy.getStatus() == BookCopyStatus.IN_TRANSIT) {
            throw new BookUnavailableException(
                    "Copy " + validCopyId + " cannot be transferred while " + copy.getStatus());
        }

        copy.markInTransit(validTargetBranchId);
        copyRepository.save(copy);
    }

    public void completeBranchTransfer(String copyId, BookCopyStatus arrivalStatus) {
        String validCopyId = InputValidator.requireNonBlank(copyId, "copyId");
        BookCopy copy = copyRepository.findByCopyId(validCopyId)
                .orElseThrow(() -> new BookNotFoundException("Copy not found: " + validCopyId));
        copy.completeTransfer(arrivalStatus);
        copyRepository.save(copy);
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }
}