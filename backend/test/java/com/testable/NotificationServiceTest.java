package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    private final NotificationService notifications = new NotificationService();

    @Test
    void sendChannelsExceptSlack() {
        assertEquals("sent:email:3", notifications.send("EMAIL", "abc"));
        assertEquals("sent:sms:2", notifications.send("SMS", "ab"));
        assertEquals("sent:push:1", notifications.send("PUSH", "z"));
        assertEquals("sent:unknown", notifications.send("FAX", "x"));
    }

    @Test
    void retryLoop() {
        assertTrue(notifications.retry(2) >= 1);
    }

    @Test
    void validateRecipient() {
        assertFalse(notifications.validateRecipient(null));
        assertFalse(notifications.validateRecipient(""));
        assertTrue(notifications.validateRecipient("bob"));
    }
}
