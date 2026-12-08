package com.library.util;

import java.time.LocalDate;

public class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidIsbn(String isbn) {
        if (isbn == null) return false;
        String cleaned = isbn.replaceAll("[\\s-]", "");
        return cleaned.matches("\\d{10}|\\d{13}");
    }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String cleaned = phone.replaceAll("[\\s()-]", "");
        return cleaned.matches("\\+?\\d{10,13}");
    }

    public static boolean isValidYear(int year) {
        int currentYear = LocalDate.now().getYear();
        return year >= 1000 && year <= currentYear + 1;
    }
}