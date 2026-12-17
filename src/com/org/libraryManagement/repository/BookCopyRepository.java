package com.org.libraryManagement.repository;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.utils.InputValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookCopyRepository {
    private final Map<String, BookCopy> copiesById = new LinkedHashMap<>();

    public void save(BookCopy copy) {
        InputValidator.requireNonNull(copy, "copy");
        copiesById.put(copy.getCopyId(), copy);
    }

    public Optional<BookCopy> findByCopyId(String copyId) {
        if (copyId == null || copyId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(copiesById.get(copyId.trim()));
    }

    public List<BookCopy> findByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return List.of();
        }
        String normalizedIsbn = isbn.trim();
        return copiesById.values().stream()
                .filter(copy -> copy.getIsbn().equals(normalizedIsbn))
                .toList();
    }

    public List<BookCopy> findByBranchId(String branchId) {
        if (branchId == null || branchId.isBlank()) {
            return List.of();
        }
        String normalizedBranchId = branchId.trim();
        return copiesById.values().stream()
                .filter(copy -> copy.getBranchId().equals(normalizedBranchId))
                .toList();
    }

    public List<BookCopy> findByStatus(BookCopyStatus status) {
        InputValidator.requireNonNull(status, "status");
        return copiesById.values().stream()
                .filter(copy -> copy.getStatus() == status)
                .toList();
    }

    public List<BookCopy> findAll() {
        return List.copyOf(new ArrayList<>(copiesById.values()));
    }

    public boolean deleteByCopyId(String copyId) {
        if (copyId == null || copyId.isBlank()) {
            return false;
        }
        return copiesById.remove(copyId.trim()) != null;
    }
}