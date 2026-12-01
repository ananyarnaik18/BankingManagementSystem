# Banking Management System

A console-based banking application built with **Java, OOP and MySQL (JDBC)**.
It supports account creation, deposits, withdrawals, balance inquiry and transaction history.

## Features
- Create customer + account (Savings or Current) with a 4-digit PIN
- Deposit and withdraw money with full validation
- PIN-protected balance inquiry and mini statement (last 5 transactions)
- Every transaction is recorded in the database with the resulting balance
- PINs are stored as SHA-256 hashes, never in plain text
- Atomic operations: the balance update and the transaction record are committed together or rolled back together
- Row locking (`SELECT ... FOR UPDATE`) prevents balance corruption from simultaneous requests

## OOP Concepts Demonstrated
| Concept | Where |
|---|---|
| **Encapsulation** | `Account`, `Customer`, `Transaction` use private fields; balance changes only through `deposit()` / `withdraw()` |
| **Inheritance** | `SavingsAccount` and `CurrentAccount` extend abstract `Account` |
| **Polymorphism** | Each subclass overrides `getMinimumBalance()` (Savings: Rs. 500 minimum, Current: Rs. 10,000 overdraft) |
| **Abstraction** | Abstract `Account` class; layered design (UI / service / DAO) |
| **Custom exceptions** | `InsufficientFundsException`, `AccountNotFoundException`, `InvalidTransactionException` |

## Tech Stack
Java 17 · JDBC · MySQL 8 · Maven

## Architecture
```
Main (console UI) -> BankService (business rules, DB transactions) -> DAOs (JDBC) -> MySQL
                          Account / SavingsAccount / CurrentAccount (domain model)
```

## Database Schema
- `customers` (customer_id, name, email, phone, address)
- `accounts` (account_number, customer_id, account_type, balance, pin_hash)
- `transactions` (txn_id, account_number, txn_type, amount, balance_after, created_at)

## Setup
1. Install JDK 17+, Maven and MySQL.
2. Create the database:
   ```
   mysql -u root -p < sql/schema.sql
   ```
3. Edit `src/main/resources/db.properties` with your MySQL username and password.
4. Run:
   ```
   mvn compile exec:java
   ```

## Project Structure
```
BankingManagementSystem/
├── pom.xml
├── sql/schema.sql
└── src/main
    ├── java/com/bank
    │   ├── Main.java
    │   ├── model/       Account, SavingsAccount, CurrentAccount, AccountFactory, Customer, Transaction
    │   ├── dao/         CustomerDAO, AccountDAO, TransactionDAO
    │   ├── service/     BankService
    │   ├── exception/   BankException + 3 subclasses
    │   └── util/        DBConnection, PinUtil
    └── resources/db.properties
```

## Possible Future Improvements
- Fund transfer between accounts
- GUI using JavaFX or Swing
- Web version using Spring Boot
