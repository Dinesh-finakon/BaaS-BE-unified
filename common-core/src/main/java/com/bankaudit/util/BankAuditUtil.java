package com.bankaudit.util;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

public final class BankAuditUtil {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private BankAuditUtil() {
        // prevent instantiation
    }

    public static boolean isEmptyString(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isNumber(String value) {
        if (isEmptyString(value)) {
            return false;
        }
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isRegexTrue(String value, String regex) {
        if (isEmptyString(value) || isEmptyString(regex)) {
            return false;
        }
        return Pattern.matches(regex, value);
    }

    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    public static Date getCurrentTimestamp() {
        return new Date();
    }

    public static String formatDate(Date date, String pattern) {
        if (date == null || isEmptyString(pattern)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }
}
