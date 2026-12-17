package com.banking.operations;

import java.util.UUID;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.banking.model.Transaction;

import com.banking.BankOperations;
import com.banking.database.DBConnection;

import java.time.LocalDate;
import com.banking.utility.AccountNumberGenerator;

import java.sql.Types;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;

import java.math.BigDecimal;
import java.sql.CallableStatement;


// CHECK THIS PART b)

public class BankingOperations implements BankOperations {

	@Override
	public void createCustomer(String name, String email, String phone) throws SQLException {
		String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, name);
			ps.setString(2, email);
			ps.setString(3, phone);
			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					System.out.println("Customer created successfully! Customer ID: " + keys.getInt(1));
				}
			}
		} catch (SQLIntegrityConstraintViolationException e) {
			System.out.println("That email is already registered.");
		}
	}

	@Override
	public void viewCustomer(int customerId) throws SQLException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					printCustomer(rs);
				} else {
					System.out.println("No customer found with ID " + customerId + ".");
				}
			}
		}
	}

	@Override
	public void viewCustomer(String email) throws SQLException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE email = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, email);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					printCustomer(rs);
				} else {
					System.out.println("No customer found with email " + email + ".");
				}
				
			}
		}
	}

	private void printCustomer(ResultSet rs) throws SQLException {
		System.out.println("Customer ID: " + rs.getInt("customer_id"));
		System.out.println("Name: " + rs.getString("customer_name"));
		System.out.println("Email: " + rs.getString("email"));
		System.out.println("Phone: " + rs.getString("phone"));
	}

	@Override
	public void showBankSummary() throws SQLException {
		String sql = "SELECT (SELECT COUNT(*) FROM customers) AS customers, "
				+ "(SELECT COUNT(*) FROM accounts) AS accounts, "
				+ "(SELECT COALESCE(SUM(balance), 0) FROM accounts) AS total";

		try (Connection conn = DBConnection.getConnection();
				Statement st = conn.createStatement();
				ResultSet rs = st.executeQuery(sql)) {
			if (rs.next()) {
				System.out.printf("Bank summary: %d customers, %d accounts, total balance %.2f%n",
						rs.getInt("customers"), rs.getInt("accounts"), rs.getDouble("total"));
			}
		}
	}
	@Override
	public void createAccount(int customerId, String accountType) throws SQLException {
		try (Connection conn = DBConnection.getConnection()) {

			String checkSql = "SELECT 1 FROM customers WHERE customer_id = ?";
			try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
				ps.setInt(1, customerId);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						System.out.println("No customer found with ID " + customerId + ". Create the customer first.");
						return;
					}
				}
			}

			long accountNumber = AccountNumberGenerator.generate();
			while (accountExists(conn, accountNumber)) {
				accountNumber = AccountNumberGenerator.generate();
			}

			String insertSql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
					+ "VALUES (?, ?, ?, 0.00, ?)";
			try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
				ps.setLong(1, accountNumber);
				ps.setInt(2, customerId);
				ps.setString(3, accountType);
				ps.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
				ps.executeUpdate();
			}
			System.out.println("Account created successfully! Account Number: " + accountNumber);
		}
	}

	private boolean accountExists(Connection conn, long accountNumber) throws SQLException {
		String sql = "SELECT 1 FROM accounts WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}
	@Override
	public void deposit(long accountNumber, double amount) throws SQLException, InvalidAccountException {
		if (!(amount > 0)) {
			throw new IllegalArgumentException("Deposit amount must be greater than zero.");
		}
		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			try {
				lockBalance(conn, accountNumber);
				changeBalance(conn, accountNumber, amount);
				recordTransaction(conn, accountNumber, "DEPOSIT", amount);
				conn.commit();
				System.out.println("Deposit successful. Amount: " + amount);
			} catch (SQLException | InvalidAccountException e) {
				conn.rollback();
				throw e;
			}
		}
	}

	@Override
	public void withdraw(long accountNumber, double amount)
			throws SQLException, InvalidAccountException, InsufficientBalanceException {
		if (!(amount > 0)) {
			throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
		}
		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			try {
				Account account = loadAccount(conn, accountNumber);
				if (!account.canWithdraw(amount)) {
					throw new InsufficientBalanceException("Insufficient balance. Available: "
							+ (account.getBalance() - account.getMinimumBalance()));
				}
				changeBalance(conn, accountNumber, -amount);
				recordTransaction(conn, accountNumber, "WITHDRAWAL", amount);
				conn.commit();
				System.out.println("Withdrawal successful. Amount: " + amount);
			} catch (SQLException | InvalidAccountException | InsufficientBalanceException e) {
				conn.rollback();
				throw e;
			}
		}
	}

	@Override
	public void checkBalance(long accountNumber) throws SQLException, InvalidAccountException {
		String call = "{CALL get_account_balance(?, ?)}";
		try (Connection conn = DBConnection.getConnection();
				CallableStatement cs = conn.prepareCall(call)) {
			cs.setLong(1, accountNumber);
			cs.registerOutParameter(2, Types.DECIMAL);
			cs.execute();
			BigDecimal balance = cs.getBigDecimal(2);
			if (balance == null) {
				throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
			}
			System.out.println("Current balance: " + balance);
		}
	}

	private double lockBalance(Connection conn, long accountNumber) throws SQLException, InvalidAccountException {
		String sql = "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
				}
				return rs.getDouble("balance");
			}
		}
	}

	
	private void changeBalance(Connection conn, long accountNumber, double delta) throws SQLException {
		String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setDouble(1, delta);
			ps.setLong(2, accountNumber);
			ps.executeUpdate();
		}
	}

	private void recordTransaction(Connection conn, long accountNumber, String type, double amount)
			throws SQLException {
		String sql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) "
				+ "VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			ps.setString(2, type);
			ps.setDouble(3, amount);
			ps.setNull(4, Types.VARCHAR);
			ps.executeUpdate();
		}
	}
	
	@Override
	public void transfer(long fromAccount, long toAccount, double amount) throws SQLException, InvalidAccountException, InsufficientBalanceException{
		
		
		if (fromAccount == toAccount) {
			throw new IllegalArgumentException("Sender and receiver accounts must be different.");	
		}
		if (!(amount > 0)) {
			throw new IllegalArgumentException("Transfer amount must be greater than zero.");
		}
		String reference = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			try {

				long first = Math.min(fromAccount, toAccount);
				long second = Math.max(fromAccount, toAccount);
				Account firstAcct = loadAccount(conn, first);
				Account secondAcct = loadAccount(conn, second);
				Account sender = (fromAccount == first) ? firstAcct : secondAcct;

				if (!sender.canWithdraw(amount)) {
					throw new InsufficientBalanceException("Insufficient balance. Available: "
							+ (sender.getBalance() - sender.getMinimumBalance()));
				}

				changeBalance(conn, fromAccount, -amount);
				changeBalance(conn, toAccount, amount);
				recordTransaction(conn, fromAccount, "TRANSFER", -amount, reference);
				recordTransaction(conn, toAccount, "TRANSFER", amount, reference);

				conn.commit();
				System.out.println("Transfer successful. Reference: " + reference);
			} catch (Exception e) {
				conn.rollback();
				throw e;
			}
		}
	}

	private void recordTransaction(Connection conn, long accountNumber, String type, double amount,
			String reference) throws SQLException {
		String sql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) "
				+ "VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			ps.setString(2, type);
			ps.setDouble(3, amount);
			ps.setString(4, reference);
			ps.executeUpdate();
		}
	}
	@Override
	public void viewTransactionHistory(long accountNumber) throws SQLException, InvalidAccountException {
		String sql = "SELECT t.transaction_id, t.account_number, t.transaction_type, t.amount, "
				+ "t.transaction_reference, t.transaction_date "
				+ "FROM transactions t JOIN accounts a ON t.account_number = a.account_number "
				+ "WHERE t.account_number = ? ORDER BY t.transaction_date, t.transaction_id";

		List<Transaction> history = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection()) {
			if (!accountExists(conn, accountNumber)) {
				throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
			}
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setLong(1, accountNumber);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						history.add(new Transaction(
								rs.getInt("transaction_id"),
								rs.getLong("account_number"),
								rs.getString("transaction_type"),
								rs.getDouble("amount"),
								rs.getString("transaction_reference"),
								rs.getTimestamp("transaction_date").toLocalDateTime()));
					}
				}
			}
		}

		if (history.isEmpty()) {
			System.out.println("No transactions found for account " + accountNumber + ".");
			return;
		}

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		System.out.println("\n--- Transaction history for " + accountNumber + " ---");
		for (Transaction t : history) {
			String ref = (t.getTransactionReference() == null) ? "-" : t.getTransactionReference();
			System.out.printf("%-20s %-12s %10.2f  %s%n",
					t.getTransactionDate().format(fmt), t.getTransactionType(), t.getAmount(), ref);
		}

		// Summary using lambdas and streams
		double deposits = history.stream()
				.filter(t -> t.getTransactionType().equals("DEPOSIT"))
				.mapToDouble(Transaction::getAmount).sum();
		double withdrawals = history.stream()
				.filter(t -> t.getTransactionType().equals("WITHDRAWAL"))
				.mapToDouble(Transaction::getAmount).sum();
		double transfersNet = history.stream()
				.filter(t -> t.getTransactionType().equals("TRANSFER"))
				.mapToDouble(Transaction::getAmount).sum();

		System.out.println("\n--- Summary ---");
		System.out.println("Transactions: " + history.size());
		System.out.printf("Total deposits:     %10.2f%n", deposits);
		System.out.printf("Total withdrawals:  %10.2f%n", withdrawals);
		System.out.printf("Net transfers:      %10.2f%n", transfersNet);
	}
	private Account loadAccount(Connection conn, long accountNumber) throws SQLException, InvalidAccountException {
		String sql = "SELECT customer_id, account_type, balance, created_date "
				+ "FROM accounts WHERE account_number = ? FOR UPDATE";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
				}
				int customerId = rs.getInt("customer_id");
				double balance = rs.getDouble("balance");
				LocalDate created = rs.getDate("created_date").toLocalDate();
				if ("Savings".equals(rs.getString("account_type"))) {
					return new SavingsAccount(accountNumber, customerId, balance, created);
				}
				return new CurrentAccount(accountNumber, customerId, balance, created);
			}
		}
	}
	
}
