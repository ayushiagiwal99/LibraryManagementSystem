package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;

import java.util.List;
import java.util.Locale;

public class AuthorSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return books.stream()
                .filter(book -> book.getAuthors().stream()
                        .anyMatch(author -> author.toLowerCase(Locale.ROOT).contains(needle)))
                .toList();
    }
}