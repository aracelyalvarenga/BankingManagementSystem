package com.banking.model;

import java.time.LocalDate;

public class SavingsAccount extends Account {
	public static final double MINIMUM_BALANCE = 100.0;
	
	public SavingsAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
		super(accountNumber, customerId, "Savings", balance, createdDate);
	}
	
	@Override
	public double getMinimumBalance() {
		return MINIMUM_BALANCE;
	}
}