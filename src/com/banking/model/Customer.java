package com.banking.model;

public class Customer {
		
		private String customerName;
		private String email;
		private String phone;
		private int customerId;
		
		
	public Customer(String customerName, String email, String phone) {
		this.customerName = customerName;
		this.email = email;
		this.phone = phone;
		}
		
	public Customer(int customerId, String customerName, String email, String phone) {
		this.customerId = customerId;
		this.customerName = customerName;
		this.email = email;
		this.phone = phone;
		}
	
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName (String customerName) {
		this.customerName = customerName;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone (String phone) {
		this.phone = phone;
	}
	public int getCustomerId() {
		return customerId;
	}
	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}
	
	
	
}


// This is milestone 1: Create Customer- Core Java, classes, objects, constructors
