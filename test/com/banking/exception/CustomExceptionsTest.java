package com.banking.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CustomExceptionsTest {

    @Test
    void invalidAccountExceptionCarriesItsMessage() {
        Exception e = new InvalidAccountException("Account 123 does not exist.");
        assertEquals("Account 123 does not exist.", e.getMessage());
    }

    @Test
    void insufficientBalanceExceptionCarriesItsMessage() {
        Exception e = new InsufficientBalanceException("Insufficient balance. Available: 50.0");
        assertEquals("Insufficient balance. Available: 50.0", e.getMessage());
    }
}