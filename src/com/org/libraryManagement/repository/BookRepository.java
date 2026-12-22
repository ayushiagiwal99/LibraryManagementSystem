package com.org.libraryManagement.repository;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.utils.InputValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookRepository {
    private final Map<String, Book> booksByIsbn = new LinkedHashMap<>();

    public void save(Book book) {
        InputValidator.requireNonNull(book, "book");
        booksByIsbn.put(book.getIsbn(), book);
    }

    public Optional<Book> findByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(booksByIsbn.get(isbn.trim()));
    }

    public List<Book> findAll() {
        return List.copyOf(new ArrayList<>(booksByIsbn.values()));
    }

    public boolean deleteByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        return booksByIsbn.remove(isbn.trim()) != null;
    }

    public boolean existsByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        return booksByIsbn.containsKey(isbn.trim());
    }
}