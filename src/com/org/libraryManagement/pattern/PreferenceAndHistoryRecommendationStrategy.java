package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.LoanRecord;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.utils.InputValidator;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class PreferenceAndHistoryRecommendationStrategy implements RecommendationStrategy {

    private static final int PREFERRED_GENRE_WEIGHT = 3;
    private static final int PREFERRED_AUTHOR_WEIGHT = 4;
    private static final int HISTORY_GENRE_WEIGHT = 2;
    private static final int HISTORY_AUTHOR_WEIGHT = 3;

    @Override
    public List<Book> recommend(Patron patron, List<Book> catalog, int limit) {
        InputValidator.requireNonNull(patron, "patron");
        InputValidator.requireNonNull(catalog, "catalog");
        if (limit <= 0 || catalog.isEmpty()) {
            return List.of();
        }

        Map<String, Book> booksByIsbn = catalog.stream()
                .collect(Collectors.toMap(Book::getIsbn, book -> book, (first, second) -> first));

        Set<String> alreadyBorrowedIsbns = new HashSet<>();
        Map<String, Integer> genreWeights = new HashMap<>();
        Map<String, Integer> authorWeights = new HashMap<>();

        for (String genre : patron.getPreferredGenres()) {
            if (genre != null && !genre.isBlank()) {
                genreWeights.merge(normalize(genre), PREFERRED_GENRE_WEIGHT, Integer::sum);
            }
        }

        for (String author : patron.getPreferredAuthors()) {
            if (author != null && !author.isBlank()) {
                authorWeights.merge(normalize(author), PREFERRED_AUTHOR_WEIGHT, Integer::sum);
            }
        }

        for (LoanRecord record : patron.getBorrowingHistory()) {
            if (record == null) {
                continue;
            }
            alreadyBorrowedIsbns.add(record.getIsbn());
            Book borrowedBook = booksByIsbn.get(record.getIsbn());
            if (borrowedBook != null) {
                for (String genre : borrowedBook.getGenres()) {
                    genreWeights.merge(normalize(genre), HISTORY_GENRE_WEIGHT, Integer::sum);
                }
                for (String author : borrowedBook.getAuthors()) {
                    authorWeights.merge(normalize(author), HISTORY_AUTHOR_WEIGHT, Integer::sum);
                }
            }
        }

        return catalog.stream()
                .filter(book -> book != null && !alreadyBorrowedIsbns.contains(book.getIsbn()))
                .map(book -> new ScoredBook(book, scoreBook(book, genreWeights, authorWeights)))
                .filter(scored -> scored.score() > 0)
                .sorted(Comparator.comparingInt(ScoredBook::score)
                        .reversed()
                        .thenComparing(scored -> scored.book().getTitle()))
                .limit(limit)
                .map(ScoredBook::book)
                .toList();
    }

    private int scoreBook(Book book,
                          Map<String, Integer> genreWeights,
                          Map<String, Integer> authorWeights) {
        int score = 0;
        for (String genre : book.getGenres()) {
            score += genreWeights.getOrDefault(normalize(genre), 0);
        }
        for (String author : book.getAuthors()) {
            score += authorWeights.getOrDefault(normalize(author), 0);
        }
        return score;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private record ScoredBook(Book book, int score) {}
}