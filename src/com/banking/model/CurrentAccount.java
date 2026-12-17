package com.banking.model;

import java.time.LocalDate;

public class CurrentAccount extends Account{
	public static final double OVERDRAFT_LIMIT = 500.0;
	
	public CurrentAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
		super(accountNumber, customerId, "Current", balance, createdDate);
	}
	
	@Override
	public double getMinimumBalance() {
		return -OVERDRAFT_LIMIT;
	}
	
}