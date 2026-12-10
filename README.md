# Hissab-Kitaab---Splitting-Bill-System-

A Java Swing desktop application that helps friends manage shared expenses, split bills, track individual contributions, and calculate who owes money to whom.

## About the Project

HissabKitaab is a bill-splitting application developed using Java and Object-Oriented Programming (OOP) concepts. It simplifies expense sharing by calculating individual shares and generating payment settlements.

The application supports equal and item-based bill splitting, different payment contributions, and situations where one person pays the entire bill.

## Features

### 1. User Account Management
- User registration and login.
- Username and password validation.
- Password hashing using SHA-256.

### 2. Bill Management
- Enter bill name and total amount.
- Select Lunch or Dinner bill types.
- Apply percentage-based discounts.
- Add optional tips.
- Automatically apply a 10% service charge to Dinner bills.

### 3. Bill Splitting
- Equal splitting among friends.
- Item-based splitting according to shared items.
- Support for different contribution amounts.
- Handles cases where one person pays the entire bill.
- Calculates individual shares and remaining balances.

### 4. Payment Settlement
- Identifies who needs to pay and who should receive money.
- Calculates outstanding amounts.
- Generates a payment settlement summary.

### 5. Additional Features
- Add and remove friends and items.
- Set payment reminders.
- Display payment information through Pie and Bar charts.
- Save and load bill information.
- Customized graphical user interface (GUI).

## Technologies Used

- Java
- Java Swing and AWT
- Java Collections Framework
- File Handling
- Object-Oriented Programming

## OOP Concepts Implemented

| Concept | Implementation |
|---|---|
| Encapsulation | Private data members with getters and setters |
| Inheritance | Person → Friends → GroupLeader / RegularMember |
| Multilevel Inheritance | Person → Friends → GroupLeader |
| Hierarchical Inheritance | GroupLeader and RegularMember |
| Abstraction | Abstract Person and Bills classes |
| Interfaces | Payable, Reportable, Summarizable |
| Polymorphism | Method overriding and dynamic method dispatch |
| Method Overloading | Multiple `calculateShare()` methods |
| Nested Class | Receipt class inside Bills |
| Generics | `Ledger<T extends Summarizable>` |
| Exception Handling | Custom `InvalidAmountException` |
| Static and Final | Static members and constants |

## How to Run

**Requirements:**
- Java Development Kit (JDK 8 or later).
- Eclipse or Visual Studio Code.

**Using Visual Studio Code:**
1. Clone or download the repository.
2. Open the project folder in VS Code.
3. Make sure the Java extensions are installed.
4. Open `HissabKitaabApp.java`.
5. Run the main method.

**Using Command Prompt:**

From the project directory, compile and run the application:

```bash
javac -d bin src/SplittingBills/*.java
java -cp bin SplittingBills.HissabKitaabApp
```

## Learning Outcomes

This project provided practical experience in applying Java OOP concepts, developing graphical user interfaces, handling files, managing collections, implementing exception handling, and solving real-world expense-sharing problems.

---

**Developed as a Java Object-Oriented Programming Final Project.**
