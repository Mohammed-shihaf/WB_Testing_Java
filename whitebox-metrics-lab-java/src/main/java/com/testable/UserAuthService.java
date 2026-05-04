package com.testable;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Authentication helpers with an intentional stream leak (no try-with-resources).
 */
public class UserAuthService {

    private int lockCount;

    public void setLockCount(int lockCount) {
        this.lockCount = lockCount;
    }

    public boolean authenticate(String user, String pass) {
        if (user == null) {
            return false;
        }
        if (pass == null) {
            return false;
        }
        if (lockCount >= 3) {
            return false;
        }
        return user.length() > 0 && pass.length() >= 8;
    }

    public String checkRole(String role) {
        return switch (role) {
            case "ADMIN" -> "full";
            case "EDITOR" -> "write";
            case "VIEWER" -> "read";
            case "GUEST" -> "limited";
            default -> "none";
        };
    }

    /**
     * Bug: {@link BufferedReader} from {@link Files#newBufferedReader(Path)} is never closed (resource leak).
     */
    public String resetPassword(String email) throws IOException {
        if (email == null) {
            throw new IllegalArgumentException("email required");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("invalid email");
        }
        Path tmp = Files.createTempFile("auth-reset", ".txt");
        Files.writeString(tmp, email);
        BufferedReader reader = Files.newBufferedReader(tmp);
        String line = reader.readLine();
        Files.deleteIfExists(tmp);
        return line;
    }
}
