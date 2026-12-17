package com.banking;

import java.sql.SQLException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

public class Main {

	private static final BankOperations ops = new BankingOperations();

	private static void displayMenu() {
		System.out.println("====================================");
		System.out.println("       BANKING MANAGEMENT SYSTEM");
		System.out.println("====================================");
		System.out.println();
		System.out.println("1. Create Customer");
		System.out.println("2. Create Bank Account");
		System.out.println("3. View Customer Details");
		System.out.println("4. Deposit Money");
		System.out.println("5. Withdraw Money");
		System.out.println("6. Check Account Balance");
		System.out.println("7. Transfer Money");
		System.out.println("8. View Transaction History");
		System.out.println("9. Exit");
		System.out.println();
	}

	public static void main(String[] args) {
		try {
			ops.showBankSummary();
		} catch (SQLException e) {
			printDbError(e);
		}

		boolean running = true;
		while (running) {
			displayMenu();
			int choice = InputUtility.readInt("Enter your choice: ");

			switch (choice) {
			case 1:
				createCustomer();
				break;
			case 2:
				createAccount();
				break;
			case 3:
				viewCustomer();
				break;
			case 4:
				deposit();
				break;
			case 5:
				withdraw();
				break;
			case 6:
				checkBalance();
				break;
			case 7:
				transfer();
				break;
			case 8:
				viewHistory();
				break;
			case 9:
				System.out.println("Goodbye!");
				running = false;
				break;
			default:
				System.out.println("Invalid choice. Please enter 1-9.\n");
			}
		}
	}

	private static void printDbError(SQLException e) {
		System.out.println("Database error: " + e.getMessage());
	}

	private static void createCustomer() {
		String name = InputUtility.readRequiredString("Enter customer name: ");
		String email = InputUtility.readRequiredString("Enter email: ");
		String phone = InputUtility.readString("Enter phone number: ");
		try {
			ops.createCustomer(name, email, phone);
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void createAccount() {
		int customerId = InputUtility.readInt("Enter customer ID: ");
		int type = InputUtility.readInt("Account type (1-Savings, 2-Current): ");
		if (type != 1 && type != 2) {
			System.out.println("Invalid account type.\n");
			return;
		}
		String accountType = (type == 1) ? "Savings" : "Current";
		try {
			ops.createAccount(customerId, accountType);
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void viewCustomer() {
		String query = InputUtility.readRequiredString("Enter customer ID or email: ");
		try {
			if (query.contains("@")) {
				ops.viewCustomer(query);
			} else {
				ops.viewCustomer(Integer.parseInt(query));
			}
		} catch (NumberFormatException e) {
			System.out.println("Enter a numeric customer ID or an email address.\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void deposit() {
		long account = InputUtility.readLong("Enter account number: ");
		double amount = InputUtility.readDouble("Enter deposit amount: ");
		try {
			ops.deposit(account, amount);
		} catch (InvalidAccountException | IllegalArgumentException e) {
			System.out.println(e.getMessage() + "\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void withdraw() {
		long account = InputUtility.readLong("Enter account number: ");
		double amount = InputUtility.readDouble("Enter withdrawal amount: ");
		try {
			ops.withdraw(account, amount);
		} catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
			System.out.println(e.getMessage() + "\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void checkBalance() {
		long account = InputUtility.readLong("Enter account number: ");
		try {
			ops.checkBalance(account);
		} catch (InvalidAccountException e) {
			System.out.println(e.getMessage() + "\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void transfer() {
		long from = InputUtility.readLong("Enter sender account number: ");
		long to = InputUtility.readLong("Enter receiver account number: ");
		double amount = InputUtility.readDouble("Enter transfer amount: ");
		try {
			ops.transfer(from, to, amount);
		} catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
			System.out.println(e.getMessage() + "\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}

	private static void viewHistory() {
		long account = InputUtility.readLong("Enter account number: ");
		try {
			ops.viewTransactionHistory(account);
		} catch (InvalidAccountException e) {
			System.out.println(e.getMessage() + "\n");
		} catch (SQLException e) {
			printDbError(e);
		}
	}
}