package com.org.libraryManagement.entity;

import com.org.libraryManagement.utils.InputValidator;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;


public class Book {
    private final String isbn;
    private String title;
    private final Set<String> authors;
    private int publicationYear;
    private final Set<String> genres;

    public Book(String isbn,
                String title,
                Collection<String> authors,
                int publicationYear,
                Collection<String> genres) {
        this.isbn = InputValidator.requireNonBlank(isbn, "isbn");
        this.title = InputValidator.requireNonBlank(title, "title");
        this.authors = new LinkedHashSet<>();
        setAuthors(authors);
        this.publicationYear = InputValidator.validatePublicationYear(publicationYear);
        this.genres = new LinkedHashSet<>();
        if (genres != null) {
            for (String genre : genres) {
                addGenre(genre);
            }
        }
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = InputValidator.requireNonBlank(title, "title");
    }

    public Set<String> getAuthors() {
        return Collections.unmodifiableSet(authors);
    }

    public void setAuthors(Collection<String> authors) {
        InputValidator.requireNonNull(authors, "authors");
        Set<String> normalized = new LinkedHashSet<>();
        for (String author : authors) {
            normalized.add(InputValidator.requireNonBlank(author, "author"));
        }
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("authors must contain at least one author");
        }
        this.authors.clear();
        this.authors.addAll(normalized);
    }

    public void addAuthor(String author) {
        authors.add(InputValidator.requireNonBlank(author, "author"));
    }

    public boolean removeAuthor(String author) {
        if (author == null) {
            return false;
        }
        if (authors.size() <= 1 && authors.contains(author.trim())) {
            throw new IllegalStateException("Book must have at least one author");
        }
        return authors.remove(author.trim());
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = InputValidator.validatePublicationYear(publicationYear);
    }

    public void addGenre(String genre) {
        genres.add(InputValidator.requireNonBlank(genre, "genre"));
    }

    public boolean removeGenre(String genre) {
        if (genre == null) {
            return false;
        }
        return genres.remove(genre.trim());
    }

    public Set<String> getGenres() {
        return Collections.unmodifiableSet(genres);
    }

    public void updateMetadata(String title,
                               Collection<String> authors,
                               int publicationYear) {
        setTitle(title);
        setAuthors(authors);
        setPublicationYear(publicationYear);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Book{" +
                "isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", authors=" + authors +
                ", publicationYear=" + publicationYear +
                ", genres=" + genres +
                '}';
    }
}