package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.Patron;

import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, List<Book> catalog, int limit);
}