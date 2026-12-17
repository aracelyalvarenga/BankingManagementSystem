CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE customers(
	customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15)
);

CREATE TABLE accounts(
	account_number BIGINT PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(12,2) NOT NULL,
    created_date DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
    );
    
CREATE TABLE transactions(
	transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    transaction_reference VARCHAR(50),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
    );
    

    



DROP PROCEDURE IF EXISTS get_account_balance;
DELIMITER $$
CREATE PROCEDURE get_account_balance(IN p_account BIGINT, OUT p_balance DECIMAL(12,2))
BEGIN
    SELECT balance INTO p_balance FROM accounts WHERE account_number = p_account;
END $$
DELIMITER ;
