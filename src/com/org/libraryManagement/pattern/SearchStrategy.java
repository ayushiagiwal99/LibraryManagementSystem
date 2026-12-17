package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;

import java.util.List;

public interface SearchStrategy {
    List<Book> search(List<Book> books, String query);
}