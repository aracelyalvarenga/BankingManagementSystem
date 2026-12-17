package com.banking.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class AccountRulesTest {

    private final LocalDate created = LocalDate.of(2026, 12, 1);

    @Test
    void savingsKeepsMinimumBalanceOf100() {
        Account savings = new SavingsAccount(1000000001L, 1, 500.0, created);
        assertEquals("Savings", savings.getAccountType());
        assertEquals(100.0, savings.getMinimumBalance());
    }

    @Test
    void savingsAllowsWithdrawalDownToTheMinimum() {
        Account savings = new SavingsAccount(1000000001L, 1, 500.0, created);
        assertTrue(savings.canWithdraw(400.0));
    }

    @Test
    void savingsBlocksWithdrawalBelowTheMinimum() {
        Account savings = new SavingsAccount(1000000001L, 1, 500.0, created);
        assertFalse(savings.canWithdraw(400.01));
    }

    @Test
    void currentAllowsOverdraftUpToTheLimit() {
        Account current = new CurrentAccount(1000000002L, 2, 100.0, created);
        assertEquals("Current", current.getAccountType());
        assertTrue(current.canWithdraw(600.0));
    }

    @Test
    void currentBlocksOverdraftBeyondTheLimit() {
        Account current = new CurrentAccount(1000000002L, 2, 100.0, created);
        assertFalse(current.canWithdraw(600.01));
    }

    @Test
    void baseAccountDoesNotAllowOverdraft() {
        Account plain = new Account(1000000003L, 3, "Savings", 50.0, created);
        assertTrue(plain.canWithdraw(50.0));
        assertFalse(plain.canWithdraw(50.01));
    }

    @Test
    void correctRuleRunsThroughTheParentReference() {
        Account[] accounts = {
            new SavingsAccount(1000000001L, 1, 150.0, created),
            new CurrentAccount(1000000002L, 2, 150.0, created)
        };
        assertFalse(accounts[0].canWithdraw(100.0));
        assertTrue(accounts[1].canWithdraw(100.0));
    }
}