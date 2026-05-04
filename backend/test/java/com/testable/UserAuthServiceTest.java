package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

class UserAuthServiceTest {

    private final UserAuthService auth = new UserAuthService();

    @Test
    void authenticateNullUserOrPass() {
        assertFalse(auth.authenticate(null, "password1"));
        assertFalse(auth.authenticate("alice", null));
    }

    @Test
    void authenticateLocked() {
        auth.setLockCount(3);
        assertFalse(auth.authenticate("alice", "password1"));
    }

    @Test
    void authenticateSuccess() {
        auth.setLockCount(0);
        assertTrue(auth.authenticate("alice", "password12"));
    }

    @Test
    void authenticateWeakPass() {
        auth.setLockCount(0);
        assertFalse(auth.authenticate("alice", "short"));
    }

    @Test
    void checkRoleBranches() {
        assertEquals("full", auth.checkRole("ADMIN"));
        assertEquals("write", auth.checkRole("EDITOR"));
        assertEquals("read", auth.checkRole("VIEWER"));
        assertEquals("limited", auth.checkRole("GUEST"));
        assertEquals("none", auth.checkRole("OTHER"));
    }

    @Test
    void resetPasswordValidation() {
        assertThrows(IllegalArgumentException.class, () -> auth.resetPassword(null));
        assertThrows(IllegalArgumentException.class, () -> auth.resetPassword("bad"));
    }

    @Test
    void resetPasswordReadsEmail() throws IOException {
        assertEquals("u@v", auth.resetPassword("u@v"));
    }
}
