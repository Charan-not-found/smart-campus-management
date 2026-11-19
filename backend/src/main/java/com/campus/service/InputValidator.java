package com.campus.service;

import java.util.Set;

public final class InputValidator {

    private InputValidator() {
    }

    public static String required(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be at most "
                    + maxLength + " characters.");
        }
        return value;
    }

    public static String optional(String value, String field, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be at most "
                    + maxLength + " characters.");
        }
        return value;
    }

    public static void oneOf(String value, String field, Set<String> allowed) {
        if (value == null || !allowed.contains(value)) {
            throw new IllegalArgumentException(field + " must be one of "
                    + String.join(", ", allowed) + ".");
        }
    }

    public static void positive(Integer value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(field + " must be positive.");
        }
    }

    public static void nonNegative(Integer value, String field) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException(field + " must be zero or greater.");
        }
    }
}
