package com.org.libraryManagement.utils;

import java.time.LocalDate;
import java.util.Objects;

public final class InputValidator {

    public static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        return Objects.requireNonNull(value, fieldName + " must not be null");
    }

    public static int validatePublicationYear(int year) {
        int maxYear = LocalDate.now().getYear() + 1;
        if (year < 1000 || year > maxYear) {
            throw new IllegalArgumentException("publicationYear out of valid range: " + year);
        }
        return year;
    }
}