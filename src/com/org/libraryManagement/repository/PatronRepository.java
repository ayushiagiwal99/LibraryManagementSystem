package com.org.libraryManagement.repository;

import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.utils.InputValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatronRepository {
    private final Map<String, Patron> patronsById = new LinkedHashMap<>();

    public void save(Patron patron) {
        InputValidator.requireNonNull(patron, "patron");
        patronsById.put(patron.getId(), patron);
    }

    public Optional<Patron> findById(String patronId) {
        if (patronId == null || patronId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(patronsById.get(patronId.trim()));
    }

    public List<Patron> findAll() {
        return List.copyOf(new ArrayList<>(patronsById.values()));
    }

    public boolean deleteById(String patronId) {
        if (patronId == null || patronId.isBlank()) {
            return false;
        }
        return patronsById.remove(patronId.trim()) != null;
    }

    public boolean existsById(String patronId) {
        if (patronId == null || patronId.isBlank()) {
            return false;
        }
        return patronsById.containsKey(patronId.trim());
    }
}