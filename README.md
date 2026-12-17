# Banking Management System

A console-based banking application built with Core Java 8, JDBC, and MySQL. Bank employees can create customers and accounts, deposit and withdraw money, check balances, transfer funds between accounts, and view transaction history.

## Tech stack

- Java 8 (Core Java, no frameworks)
- JDBC with MySQL Connector/J
- MySQL 8
- Maven (dependency management)
- JUnit 5 and JaCoCo (unit tests and coverage)

## Setup

1. **Create the database.** Run `schema.sql` in MySQL Workbench (or `mysql -u root -p < schema.sql`). This creates `banking_db` with the `customers`, `accounts`, and `transactions` tables.
2. **Add your credentials.** Copy `resources/db.properties.example` to `resources/db.properties` and put your MySQL password in it:
   ```
   db.url=jdbc:mysql://localhost:3306/banking_db
   db.user=root
   db.password=YOUR_PASSWORD
   ```
   `db.properties` is listed in `.gitignore`, so your password is never committed.
3. **Build.** Import the project into Eclipse as a Maven project (or run `mvn compile`) so the MySQL driver is downloaded. A full JDK (17 or newer) is required.
4. **Run.** Run `com.banking.Main` as a Java application and use the console menu.
5. **Test (optional).** Run `mvn clean test`. The coverage report is written to `target/site/jacoco/index.html`.

## Menu

| Option | Feature |
|---|---|
| 1 | Create customer (name, email, phone) |
| 2 | Create bank account (Savings or Current) |
| 3 | View customer details, by ID or by email |
| 4 | Deposit money |
| 5 | Withdraw money |
| 6 | Check account balance |
| 7 | Transfer money between two accounts |
| 8 | View transaction history, with a summary |
| 9 | Exit |

## Project structure

```
src/com/banking/
  Main.java                 Menu loop and console workflow
  BankOperations.java       Interface listing the supported operations
  model/                    Customer, Account, SavingsAccount, CurrentAccount, Transaction
  operations/               BankingOperations: JDBC logic and validation
  database/                 DBConnection: reads db.properties, returns a Connection
  exception/                InvalidAccountException, InsufficientBalanceException
  utility/                  InputUtility, AccountNumberGenerator
test/com/banking/           JUnit tests for models, exceptions, and utilities
resources/db.properties     Database settings (local only, not committed)
schema.sql                  Database, table, and stored procedure definitions
```

## Design notes

- **Interface and implementation.** `Main` talks to the `BankOperations` interface, and `BankingOperations` implements it, so the menu code never contains SQL.
- **PreparedStatement** is used for every query that takes user input, which prevents SQL injection. One fixed summary query uses a plain `Statement`, and the balance check calls a stored procedure through a `CallableStatement`.
- **Transactions.** Deposits, withdrawals, and transfers turn auto-commit off and commit once everything has succeeded. If any step fails, the whole operation is rolled back.
- **Fund transfer.** A transfer updates both balances and writes two transaction rows that share one reference (`TRF-...`): a negative row for the sender and a positive row for the receiver. Account rows are locked in a fixed order to avoid deadlocks.
- **Account types.** `SavingsAccount` and `CurrentAccount` extend `Account` and override `getMinimumBalance()`. Savings must keep a balance of at least 100, and Current accounts may overdraw by up to 500. `withdraw` and `transfer` apply the right rule polymorphically.
- **Overloading.** `viewCustomer(int customerId)` and `viewCustomer(String email)`.
- **Collections, lambdas, and streams.** Transaction history is loaded into a `List<Transaction>`, and the summary totals are calculated with `filter` and `mapToDouble(...).sum()`.
- **Input handling.** `InputUtility` re-prompts on invalid input, so bad input never crashes the app.

## Validation rules implemented

1. Customer email must be unique.
2. Account numbers are unique (the generator retries on a collision).
3. An account can only be created for an existing customer.
4. Deposit amounts must be greater than zero.
5. Withdrawal amounts must be greater than zero.
6. A withdrawal cannot exceed the available balance (including the account-type rules above).
7. A transfer cannot use the same sender and receiver.
8. Both accounts must exist before a transfer.
9. A transfer is atomic: both balance updates and both transaction rows succeed, or none do.
10. Every successful deposit, withdrawal, and transfer is recorded in the transaction history.
11. Invalid menu choices and malformed input are handled without ending the program.

## Testing

Unit tests cover the business rules that do not need a database: the Savings and Current withdrawal rules, the model classes, the custom exceptions, and the account number generator. Those packages are 94-100% covered. The JDBC code was tested manually against all 11 validation rules, so overall coverage is low (about 12%). Covering it automatically would need a test database or a mocking layer.

## Known limitations

- Balances use `double` in Java. `BigDecimal` would be more accurate for real money.
- A real bank would also need authentication and authorization, auditing, and protection against duplicate submissions (idempotency).
- Deposits and withdrawals store positive amounts, while transfers store negative amounts for the sender, so the history summary reports transfers as a net total.

## Possible next steps

Convert to a Spring Boot REST API, add authentication, and build a web front end.
