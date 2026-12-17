package com.banking.model;

import java.time.LocalDate;

public class Account {
	
		private long accountNumber;
		private int customerId;
		private String accountType;
		private double balance;
		private LocalDate createdDate;
		
	public Account(long accountNumber, int customerId, String accountType, double balance, LocalDate createdDate){
		this.accountNumber = accountNumber;
		this.customerId = customerId;
		this.accountType = accountType;
		this.balance = balance;
		this.createdDate = createdDate;	
	}
	
	public long getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(long accountNumber) {
		this.accountNumber = accountNumber;
	}
	public int getCustomerId() {
		return customerId;
	}
	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public double getBalance() {
		return balance;
	}
	public void setBalance(double balance) {
		this.balance = balance;
	}
	public LocalDate getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}
	public double getMinimumBalance() {
		return 0.0;
	}
	public boolean canWithdraw(double amount) {
		return balance - amount >= getMinimumBalance();
	}

	}

