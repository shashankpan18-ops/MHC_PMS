package com.mhcpms.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{7,18}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidDate(String isoDate) {
        if (isBlank(isoDate)) {
            return false;
        }
        try {
            LocalDate.parse(isoDate.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static Double parsePositiveDouble(String raw) {
        try {
            double val = Double.parseDouble(raw.trim());
            return val >= 0 ? val : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static Integer parseAssessmentScore(String raw) {
        try {
            int val = Integer.parseInt(raw.trim());
            return (val >= 0 && val <= 27) ? val : null;
        } catch (Exception e) {
            return null;
        }
    }
}
