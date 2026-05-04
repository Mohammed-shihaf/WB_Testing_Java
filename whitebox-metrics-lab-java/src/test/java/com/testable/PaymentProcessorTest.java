package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PaymentProcessorTest {

    private final PaymentProcessor processor = new PaymentProcessor();

    @Test
    void processPaymentCreditDebitBank() {
        assertEquals("processed:credit:10.0", processor.processPayment(10, "CREDIT"));
        assertEquals("processed:debit:5.5", processor.processPayment(5.5, "DEBIT"));
        assertEquals("processed:bank:1.0", processor.processPayment(1, "BANK_TRANSFER"));
    }

    @Test
    void processPaymentRejectsNonPositive() {
        assertThrows(IllegalArgumentException.class, () -> processor.processPayment(0, "CREDIT"));
        assertThrows(IllegalArgumentException.class, () -> processor.processPayment(-1, "DEBIT"));
    }

    @Test
    void processPaymentUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> processor.processPayment(1, "WIRE"));
    }

    @Test
    void applyDiscountTiers() {
        assertEquals(80.0, processor.applyDiscount(100, "PREMIUM"));
        assertEquals(90.0, processor.applyDiscount(100, "STANDARD"));
        assertEquals(40.0, processor.applyDiscount(40, "BASIC"));
    }

    @Test
    void refundNonEmpty() {
        assertTrue(processor.refund("tx-1"));
    }

    @Test
    void refundBlankLineFalse() {
        assertFalse(processor.refund(""));
    }
}
