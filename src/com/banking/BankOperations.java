package com.banking;

import java.sql.SQLException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;

public interface BankOperations {
    void createCustomer(String name, String email, String phone) throws SQLException;
    void viewCustomer(int customerId) throws SQLException;
    void viewCustomer(String email) throws SQLException;
    void createAccount(int customerId, String accountType) throws SQLException;
    
    void deposit(long accountNumber, double amount) throws SQLException, InvalidAccountException;
    void withdraw(long accountNumber, double amount) throws SQLException, InvalidAccountException, InsufficientBalanceException;
    void checkBalance(long accountNumber) throws SQLException, InvalidAccountException;
    
    void transfer(long fromAccount, long toAccount, double amount) throws SQLException, InvalidAccountException, InsufficientBalanceException;

    void viewTransactionHistory(long accountNumber) throws SQLException, InvalidAccountException;
    
    void showBankSummary() throws SQLException;
}
 
 