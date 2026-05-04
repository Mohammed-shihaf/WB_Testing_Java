package com.testable;

import java.util.regex.Pattern;

public class DataValidator {

    private static final Pattern EMAIL = Pattern.compile("^[^@]+@[^@]+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{7,15}$");
    private static final Pattern URL = Pattern.compile("^https?://\\S+$");
    private static final Pattern DATE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    public boolean validate(String input, String type) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        return switch (type) {
            case "EMAIL" -> EMAIL.matcher(input).matches();
            case "PHONE" -> PHONE.matcher(input).matches();
            case "URL" -> URL.matcher(input).matches();
            case "DATE" -> DATE.matcher(input).matches();
            default -> input.length() <= 32;
        };
    }

    public String sanitize(String input) {
        if (input == null) {
            return "";
        }
        if (input.length() > 255) {
            return input.substring(0, 255);
        }
        return input;
    }
}
