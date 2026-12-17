package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;

import java.util.List;

public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String normalizedIsbn = query.trim();
        return books.stream()
                .filter(book -> book.getIsbn().equals(normalizedIsbn))
                .toList();
    }
}