# IBA-Bank-OOP-Project
Console Banking System in Java with JDBC and Exception Handling

# IBA Bank – Console based Banking System

**Student Name:** Yasir Hussain
**CMS:** 023-25-0127 | Section D
**Course:** Object Oriented Programming (OOP)
**Project Type:** Individual

# Video Link

https://drive.google.com/file/d/11bBXbK6BmI63EvYupyN7VcOaxguXPDBg/view?usp=drivesdk

## Project Overview

IBA Bank is a console-based Banking System built in Java. It allows users to create Saving and Current accounts, perform deposits, withdrawals, and transfers, and view transaction history. All data is stored in a **MySQL database**, so it persists even after the program is closed and reopened.

## Features

| # | Feature | Description |
|---|---|---|
| 1 | Create Account | Create a Saving or Current account with CNIC, name, phone, and opening balance |
| 2 | Deposit | Add money to any account |
| 3 | Withdraw | Withdraw money with balance validation |
| 4 | Check Balance | View current balance by CNIC |
| 5 | Transfer | Transfer money between two accounts by account number |
| 6 | Account Detail | View full account info by CNIC |
| 7 | Search Account | Search any account by Account Number |
| 8 | Transaction History | View last 10 transactions pulled from MySQL |
| 9 | Exit | Safely closes the database connection and exits |


## OOP Concepts Used

### 1. Abstraction
`BankAccount` is an **abstract class** — it defines the structure but forces subclasses to implement their own `deposit()` and `withdraw()` methods.
```java
public abstract void deposit(double amount) throws BankingException, SQLException;
public abstract void withdraw(double amount) throws BankingException, SQLException;
```

### 2. Inheritance
Both `SavingAccount` and `CurrentAccount` **extend** `BankAccount` and inherit common fields like `cnicNo`, `name`, `phoneNo`, and transaction history logic.
```java
class SavingAccount extends BankAccount { ... }
class CurrentAccount extends BankAccount { ... }
```

### 3. Polymorphism
The same method name `deposit()` and `withdraw()` behaves according to the object type at runtime — Saving or Current.
```java
BankAccount acc = new SavingAccount(...);
acc.deposit(500);  // calls SavingAccount's deposit()
```

### 4. Encapsulation
All fields in `BankAccount` are **private** and accessed only through public getter methods.
```java
private String cnicNo;
public String getCnic() { return cnicNo; }
```

## Exception Handling

The project uses a single custom exception class `BankingException` with an **Enum** to categorize error types, replacing 5 separate exception classes with one clean design.

```java
public enum ErrorType {
    INSUFFICIENT_BALANCE,
    INVALID_AMOUNT,
    ACCOUNT_NOT_FOUND,
    ACCOUNT_ALREADY_EXISTS,
    INVALID_INPUT
}
```

**Static factory methods** make throwing errors clean and readable:
```java
throw BankingException.insufficientBalance("Insufficient balance! Available: " + balance);
throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);
throw BankingException.invalidInput("Name cannot be empty.");
```

All errors are caught in one place:
```java
catch (BankingException e) {
    System.out.println("[ERROR] " + e.getMessage());
}
```

## JDBC – Database Integration

The project connects to a **MySQL database** using JDBC (Java Database Connectivity).

### DBConnection class
Manages a single reusable connection using the Singleton pattern:
```java
conn = DriverManager.getConnection(URL, USER, PASSWORD);
```

### What gets saved to DB

| Action | DB Operation |
|---|---|
| Program starts | `SELECT * FROM accounts` — loads all accounts into memory |
| Create account | `INSERT INTO accounts` |
| Deposit / Withdraw | `UPDATE accounts SET balance = ?` |
| Any transaction | `INSERT INTO transactions` |
| View history | `SELECT FROM transactions WHERE account_number = ?` |

### Duplicate Account Number Fix
On startup, the program reads the highest existing account number from DB and syncs the static counter — so restarting never causes duplicate key errors.

## Database Setup

Run this SQL in MySQL Workbench or phpMyAdmin:

```sql
CREATE DATABASE IF NOT EXISTS iba_bank;
USE iba_bank;

CREATE TABLE IF NOT EXISTS accounts (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    cnic           VARCHAR(13)    NOT NULL,
    name           VARCHAR(100)   NOT NULL,
    phone          VARCHAR(13)    NOT NULL,
    balance        DOUBLE         NOT NULL DEFAULT 0,
    account_number VARCHAR(30)    NOT NULL UNIQUE,
    account_type   ENUM('SAVING','CURRENT') NOT NULL,
    created_at     TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(30)    NOT NULL,
    description    VARCHAR(255)   NOT NULL,
    created_at     TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);
```

## Project Structure

```
OOP Project/
│
├── ProjectBank.java      → Main class (entry point)
├── Bank.java             → Menu UI and all user interactions
├── BankAccount.java      → Abstract base class
├── SavingAccount.java    → Saving account logic
├── CurrentAccount.java   → Current account logic
├── BankManager.java      → Manages account arrays + DB load/save
├── DBConnection.java     → MySQL connection manager
└── BankingException.java → Custom exception with ErrorType enum
```

## How to Run

**Requirements:**
- Java JDK 8 or above
- MySQL Server running on port `3307`
- `mysql-connector-j` JAR added to classpath

**Steps:**
1. Set up the database using the SQL above
2. Add the MySQL connector JAR to your project in your IDE
3. Compile and run `ProjectBank.java`
4. Type `bank` when prompted to enter the system

**Default DB credentials in `DBConnection.java`:**
```
URL      : jdbc:mysql://localhost:3307/iba_bank
USER     : root
PASSWORD : 12345
```
Change these if your MySQL setup is different.

## Input Validations

| Field | Rule |
|---|---|
| CNIC | Exactly 13 digits, numbers only |
| Phone | `03xxxxxxxxx` (11 digits) or `+923xxxxxxxxx` (13 chars) |
| Opening Balance | Minimum Rs 100 |
| Deposit / Withdraw Amount | Must be greater than 0 |
| Transfer Amount | Minimum Rs 5 |
| Account Number (Search) | Cannot be empty |
