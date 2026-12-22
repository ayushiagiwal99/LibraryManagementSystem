package com.org.libraryManagement.service;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.pattern.RecommendationStrategy;
import com.org.libraryManagement.repository.BookRepository;
import com.org.libraryManagement.repository.PatronRepository;
import com.org.libraryManagement.utils.InputValidator;

import java.util.List;

public class RecommendationService {
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private RecommendationStrategy recommendationStrategy;

    public RecommendationService(BookRepository bookRepository,
                                 PatronRepository patronRepository,
                                 RecommendationStrategy recommendationStrategy) {
        this.bookRepository = InputValidator.requireNonNull(bookRepository, "bookRepository");
        this.patronRepository = InputValidator.requireNonNull(patronRepository, "patronRepository");
        this.recommendationStrategy = InputValidator.requireNonNull(recommendationStrategy, "recommendationStrategy");
    }

    public void setRecommendationStrategy(RecommendationStrategy recommendationStrategy) {
        this.recommendationStrategy = InputValidator.requireNonNull(recommendationStrategy, "recommendationStrategy");
    }

    public List<Book> recommendBooksForPatron(String patronId, int limit) {
        String validPatronId = InputValidator.requireNonBlank(patronId, "patronId");
        Patron patron = patronRepository.findById(validPatronId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown patronId: " + validPatronId));

        return recommendationStrategy.recommend(patron, bookRepository.findAll(), limit);
    }
}