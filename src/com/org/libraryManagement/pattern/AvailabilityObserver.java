package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.Patron;

public interface AvailabilityObserver {
    void onBookAvailable(Book book, BookCopy copy, Patron patron);
}