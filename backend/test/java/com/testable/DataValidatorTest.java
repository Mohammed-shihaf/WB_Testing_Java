package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DataValidatorTest {

    private final DataValidator validator = new DataValidator();

    @Test
    void validateNullOrEmpty() {
        assertFalse(validator.validate(null, "EMAIL"));
        assertFalse(validator.validate("", "EMAIL"));
    }

    @Test
    void validateTypedPatterns() {
        assertTrue(validator.validate("a@b", "EMAIL"));
        assertFalse(validator.validate("bad", "EMAIL"));
        assertTrue(validator.validate("1234567", "PHONE"));
        assertFalse(validator.validate("abc", "PHONE"));
        assertTrue(validator.validate("https://x", "URL"));
        assertFalse(validator.validate("ftp://x", "URL"));
        assertTrue(validator.validate("2024-01-01", "DATE"));
        assertFalse(validator.validate("01-01-2024", "DATE"));
    }

    @Test
    void validateDefaultBranch() {
        assertTrue(validator.validate("short", "OTHER"));
        assertFalse(validator.validate("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "OTHER"));
    }

    @Test
    void sanitize() {
        assertEquals("", validator.sanitize(null));
        assertEquals("ok", validator.sanitize("ok"));
        String longStr = "x".repeat(300);
        assertEquals(255, validator.sanitize(longStr).length());
    }
}
