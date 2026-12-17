package com.banking.utility;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class AccountNumberGeneratorTest {

    @Test
    void generatedNumbersAlwaysHaveTenDigits() {
        for (int i = 0; i < 1000; i++) {
            long number = AccountNumberGenerator.generate();
            assertTrue(number >= 1000000000L && number <= 9999999999L,
                    "Not a 10-digit number: " + number);
        }
    }
}