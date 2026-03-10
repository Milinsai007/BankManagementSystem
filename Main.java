# Console Banking Management System
### Java Edition — OOP Project

---

## Project Structure

```
BankingApp/
│
├── src/
│   ├── Main.java                    ← Entry point + all console menus
│   │
│   ├── models/
│   │   ├── TransactionType.java     ← Enum: DEPOSIT, WITHDRAWAL, TRANSFER, INTEREST
│   │   ├── Transaction.java         ← Encapsulates one transaction record
│   │   ├── Account.java             ← Abstract base class (Abstraction)
│   │   ├── SavingsAccount.java      ← Extends Account (Inheritance + Polymorphism)
│   │   ├── CheckingAccount.java     ← Extends Account (Inheritance + Polymorphism)
│   │   ├── FixedDepositAccount.java ← Extends Account (Inheritance + Polymorphism)
│   │   ├── Person.java              ← Base class for Customer
│   │   └── Customer.java            ← Extends Person, manages accounts
│   │
│   ├── services/
│   │   └── Bank.java                ← Central registry & business logic
│   │
│   └── utils/
│       ├── Validator.java           ← Input validation + re-prompting loops
│       └── Display.java             ← UI helpers (menus, banners, formatting)
│
├── compile_and_run.sh               ← Linux/macOS run script
├── compile_and_run.bat              ← Windows run script
└── README.md
```

---

## OOP Principles Applied

| Principle         | Where Applied |
|-------------------|---------------|
| **Abstraction**   | `Account` is an `abstract class` with 3 abstract methods: `getAccountType()`, `getInterestRate()`, `getMinimumBalance()` |
| **Encapsulation** | All fields are `private`; exposed via getters/setters with validation |
| **Inheritance**   | `Customer extends Person`; all 3 account types `extend Account` |
| **Polymorphism**  | Each account type overrides abstract methods + `withdraw()` differently |

---

## Account Types

| Type            | Interest | Min Balance | Special Rule               |
|-----------------|----------|-------------|----------------------------|
| SavingsAccount  | 4.5% p.a.| ₹1,000      | Max 5 withdrawals/month    |
| CheckingAccount | 0%       | ₹0          | Overdraft up to ₹10,000    |
| FixedDeposit    | 7.5% p.a.| ₹5,000      | Locked (use Break FD)      |

---

## Features

- Customer registration with full input validation (name, email, phone, DOB, 4-digit PIN)
- Secure login with PIN verification
- Open / view / close accounts
- Deposit, Withdraw, Fund Transfer between accounts
- Apply interest manually
- View full transaction history / account statement
- Break Fixed Deposit (premature closure)
- Update profile fields / Change PIN
- Bank-wide summary statistics

---

## How to Run

### Prerequisites
- **Java 17+** (uses `instanceof` pattern matching)

### Linux / macOS
```bash
cd BankingApp
bash compile_and_run.sh
```

### Windows
```cmd
cd BankingApp
compile_and_run.bat
```

### Manual
```bash
cd BankingApp
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

---

## Demo Account (pre-loaded)
| Field | Value |
|-------|-------|
| Email | `demo@bank.com` |
| PIN   | `1234` |
| Accounts | 1 Savings (₹5,000) + 1 Checking (₹2,000) |
