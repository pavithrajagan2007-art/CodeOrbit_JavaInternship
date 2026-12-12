
# NovaBank – Personal Banking Management System

NovaBank is a Java Swing-based personal banking simulation developed as part of the CodeOrbit Tech Java Programming Internship.

It provides a graphical interface for customers to create accounts, manage balances, transfer money, and view transaction records.

## Features

- Customer registration with automatically generated account numbers.
- Secure login using account number and PIN.
- Deposit and withdrawal operations.
- Money transfers between registered accounts.
- Transaction history with date and time.
- PIN change functionality.
- Exportable account statements.
- Persistent local data storage.
- Salted PIN hashing using PBKDF2WithHmacSHA256.

## Technologies Used

- Java
- Java Swing and AWT
- Object-Oriented Programming
- Java File Handling and Serialization
- PBKDF2WithHmacSHA256

## Project Structure

```text
CodeOrbit_BankAccount/
│
├── BankAccountSimulation.java
├── README.md
└── bank_data.dat  (generated when the application runs)
```

## How to Run

1. Install the Java JDK.
2. Open the project folder in VS Code.
3. Open the terminal.
4. Compile the program:

```bash
javac BankAccountSimulation.java
```

5. Run the application:

```bash
java BankAccountSimulation
```

## Data Storage

Account information and transaction records are stored locally using Java serialization.

The `bank_data.dat` file is automatically created when account data is saved.

## Security and Disclaimer

PINs are stored as salted PBKDF2 hashes rather than plain text.

This project is an educational banking simulation. It is not connected to real banking services and is not intended for production financial use.

## Developed As Part Of

**CodeOrbit Tech – Java Programming Internship**

December 2026 – January 2027
