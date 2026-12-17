package com.org.libraryManagement.pattern;

import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.Patron;

public class EmailNotificationObserver implements AvailabilityObserver {
    @Override
    public void onBookAvailable(Book book, BookCopy copy, Patron patron) {
        System.out.printf("Notification sent to %s <%s>: '%s' (ISBN: %s, Copy: %s) is now available at branch %s%n",
                patron.getName(),
                patron.getEmailAddress(),
                book.getTitle(),
                book.getIsbn(),
                copy.getCopyId(),
                copy.getBranchId());
    }
}