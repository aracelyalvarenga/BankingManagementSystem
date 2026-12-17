package com.banking.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

public class ModelClassesTest {

    @Test
    void customerStoresAllFields() {
        Customer c = new Customer(7, "Maria", "maria@email.com", "5551234");
        assertEquals(7, c.getCustomerId());
        assertEquals("Maria", c.getCustomerName());
        assertEquals("maria@email.com", c.getEmail());
        assertEquals("5551234", c.getPhone());
    }

    @Test
    void customerSettersChangeValues() {
        Customer c = new Customer("Maria", "maria@email.com", "5551234");
        c.setCustomerId(9);
        c.setCustomerName("Maria L");
        c.setEmail("new@email.com");
        c.setPhone("5559999");
        assertEquals(9, c.getCustomerId());
        assertEquals("Maria L", c.getCustomerName());
        assertEquals("new@email.com", c.getEmail());
        assertEquals("5559999", c.getPhone());
    }

    @Test
    void accountSettersChangeValues() {
        Account a = new Account(1000000001L, 1, "Savings", 0.0, LocalDate.of(2026, 12, 1));
        a.setBalance(250.5);
        a.setAccountType("Current");
        a.setCustomerId(4);
        a.setAccountNumber(1000000009L);
        a.setCreatedDate(LocalDate.of(2026, 12, 2));
        assertEquals(250.5, a.getBalance());
        assertEquals("Current", a.getAccountType());
        assertEquals(4, a.getCustomerId());
        assertEquals(1000000009L, a.getAccountNumber());
        assertEquals(LocalDate.of(2026, 12, 2), a.getCreatedDate());
    }

    @Test
    void transactionStoresAllFields() {
        LocalDateTime when = LocalDateTime.of(2026, 12, 16, 10, 30);
        Transaction t = new Transaction(1, 1000000001L, "TRANSFER", -100.0, "TRF-ABC12345", when);
        assertEquals(1, t.getTransactionId());
        assertEquals(1000000001L, t.getAccountNumber());
        assertEquals("TRANSFER", t.getTransactionType());
        assertEquals(-100.0, t.getAmount());
        assertEquals("TRF-ABC12345", t.getTransactionReference());
        assertEquals(when, t.getTransactionDate());
    }

    @Test
    void transactionSettersChangeValues() {
        Transaction t = new Transaction(1, 1000000001L, "DEPOSIT", 10.0, null, LocalDateTime.now());
        t.setAmount(20.0);
        t.setTransactionType("WITHDRAWAL");
        t.setTransactionReference("REF");
        assertEquals(20.0, t.getAmount());
        assertEquals("WITHDRAWAL", t.getTransactionType());
        assertEquals("REF", t.getTransactionReference());
    }
}