package com.org.libraryManagement.entity;

import com.org.libraryManagement.constants.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Patron extends Person {
    private final List<LoanRecord> borrowingHistory;
    private final Set<String> preferredGenres;
    private final Set<String> preferredAuthors;

    public Patron(String name, String mobile, String email) {
        super(Constants.MEMBER_PREFIX, name, mobile, email);
        this.borrowingHistory = new ArrayList<>();
        this.preferredGenres = new LinkedHashSet<>();
        this.preferredAuthors = new LinkedHashSet<>();
    }


    public void addLoanRecord(LoanRecord record) {
        borrowingHistory.add(Objects.requireNonNull(record, "record must not be null"));
    }

    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public void addPreferredGenre(String genre) {
        preferredGenres.add(normalize(genre, "genre"));
    }

    public void removePreferredGenre(String genre) {
        if (genre != null) {
            preferredGenres.remove(genre.trim());
        }
    }

    public Set<String> getPreferredGenres() {
        return Collections.unmodifiableSet(preferredGenres);
    }

    public void addPreferredAuthor(String author) {
        preferredAuthors.add(normalize(author, "author"));
    }

    public void removePreferredAuthor(String author) {
        if (author != null) {
            preferredAuthors.remove(author.trim());
        }
    }

    public Set<String> getPreferredAuthors() {
        return Collections.unmodifiableSet(preferredAuthors);
    }

    private static String normalize(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    @Override
    public String toString() {
        return "Patron{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", email='" + getEmailAddress() + '\'' +
                ", loans=" + borrowingHistory.size() +
                ", preferredGenres=" + preferredGenres +
                ", preferredAuthors=" + preferredAuthors +
                '}';
    }
}