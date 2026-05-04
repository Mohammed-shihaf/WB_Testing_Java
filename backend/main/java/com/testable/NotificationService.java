package com.testable;

public class NotificationService {

    public String send(String channel, String msg) {
        return switch (channel) {
            case "EMAIL" -> "sent:email:" + msg.length();
            case "SMS" -> "sent:sms:" + msg.length();
            case "PUSH" -> "sent:push:" + msg.length();
            case "SLACK" -> "sent:slack:" + msg.length();
            default -> "sent:unknown";
        };
    }

    public int retry(int maxAttempts) {
        int attempts = 0;
        for (int i = 0; i < maxAttempts; i++) {
            attempts++;
            if (i == 2) {
                break;
            }
        }
        return attempts;
    }

    public boolean validateRecipient(String r) {
        if (r == null) {
            return false;
        }
        if (r.toLowerCase().isEmpty()) {
            return false;
        }
        return true;
    }
}
