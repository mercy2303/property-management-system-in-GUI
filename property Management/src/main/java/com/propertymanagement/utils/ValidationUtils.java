package com.propertymanagement.utils;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isPositiveNumber(BigDecimal number) {
        return number != null && number.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isFilled(String str) {
        return !isNullOrEmpty(str);
    }

    public static boolean isEmail(String email) {
        return isValidEmail(email);
    }

    public static boolean isPositiveDouble(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            return Double.parseDouble(value) > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
