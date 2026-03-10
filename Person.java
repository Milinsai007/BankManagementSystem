import models.*;
import services.Bank;
import utils.Display;
import utils.Validator;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║     Console Banking Management System — Java Edition        ║
 * ║     OOP: Encapsulation · Inheritance · Polymorphism ·       ║
 * ║           Abstraction                                        ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 *  Run:  javac -d out -sourcepath src src/Main.java && java -cp out Main
 */
public class Main {

    private static final Bank     bank = new Bank("BANK — Console Banking System");
    private static       Customer currentCustomer = null;

    // ═══════════════════════════════════════════════════════════════════════
    //  AUTH
    // ═══════════════════════════════════════════════════════════════════════
    static void register() {
        Display.section("New Customer Registration");
        try {
            String name    = Validator.readValidated("  Full Name        : ", Validator::validateName);
            String email   = Validator.readValidated("  Email Address    : ", Validator::validateEmail);
            String phone   = Validator.readValidated("  Phone (10-digit) : ", Validator::validatePhone);
            String address = Validator.readLine(     "  Address          : ");
            String dob     = Validator.readValidated("  DOB (YYYY-MM-DD) : ", Validator::validateDob);
            String pin     = Validator.readValidated("  Set 4-digit PIN  : ", Validator::validatePin);
            String cpin    = Validator.readLine(     "  Confirm PIN      : ");

            if (!pin.equals(cpin)) { Display.error("PINs do not match. Registration cancelled."); return; }

            Customer cust = bank.registerCustomer(name, email, phone, address, dob, pin);
            Display.success("Registration successful! Your Customer ID: " + cust.getCustomerId());
            System.out.println(cust.getProfile());
        } catch (Exception e) {
            Display.error(e.getMessage());
        }
        Display.pressEnter();
    }

    static void login() {
        Display.section("Customer Login");
        try {
            String email = Validator.readValidated("  Email : ", Validator::validateEmail);
            String pin   = Validator.readLine(     "  PIN   : ");
            Customer cust = bank.findByEmail(email);
            if (!cust.verifyPin(pin)) { Display.error("Incorrect PIN. Access denied."); return; }
            currentCustomer = cust;
            Display.success("Welcome back, " + cust.getName() + "!");
        } catch (Exception e) {
            Display.error(e.getMessage());
            Display.pressEnter();
        }
    }

    static void logout() {
        currentCustomer = null;
        Display.success("Logged out successfully.");
        Display.pressEnter();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ACCOUNT MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════════
    static void openAccount() {
        Display.section("Open New Account");
        String choice = Display.menu("Account Type",
            "Savings Account  (4.5% p.a., min ₹1,000, 5 withdrawals/month)",
            "Checking Account (No interest, overdraft up to ₹10,000)",
            "Fixed Deposit    (7.5% p.a., min ₹5,000, locked)");
        try {
            Account acc = null;
            if (choice.equals("1")) {
                double amt = Validator.readAmount("  Initial Deposit (min ₹1,000): ₹");
                if (amt < 1000) { Display.error("Minimum initial deposit is ₹1,000."); Display.pressEnter(); return; }
                acc = bank.openSavingsAccount(currentCustomer, amt);
            } else if (choice.equals("2")) {
                double amt = Validator.readAmount("  Initial Deposit         : ₹");
                double od  = Validator.readAmount("  Overdraft Limit         : ₹");
                acc = bank.openCheckingAccount(currentCustomer, amt, od);
            } else if (choice.equals("3")) {
                double amt    = Validator.readAmount("  Principal (min ₹5,000)  : ₹");
                int    tenure = Validator.readInt("  Tenure in months (1-120): ", 1, 120);
                acc = bank.openFDAccount(currentCustomer, amt, tenure);
            } else return;

            Display.success("Account opened successfully!");
            System.out.println(acc.getSummary());
        } catch (Exception e) {
            Display.error(e.getMessage());
        }
        Display.pressEnter();
    }

    static void viewAccounts() {
        Display.section("My Accounts");
        if (currentCustomer.getAccounts().isEmpty()) {
            Display.info("You have no accounts. Open one from the account menu.");
            Display.pressEnter(); return;
        }
        for (Account acc : currentCustomer.getAccounts().values()) {
            System.out.println(acc.getSummary());
            System.out.println();
        }
        Display.pressEnter();
    }

    static void closeAccount() {
        Display.section("Close Account");
        try {
            String accNo = Validator.readLine("  Account Number to close: ").toUpperCase();
            Account acc = currentCustomer.getAccount(accNo);
            System.out.println(acc.getSummary());
            if (Validator.confirm("Are you sure you want to close this account?")) {
                bank.closeAccount(currentCustomer, accNo);
                Display.success("Account " + accNo + " has been closed.");
            }
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  TRANSACTIONS
    // ═══════════════════════════════════════════════════════════════════════
    static Account selectAccount(String prompt) {
        String accNo = Validator.readLine(prompt).toUpperCase();
        return currentCustomer.getAccount(accNo);
    }

    static void deposit() {
        Display.section("Deposit Funds");
        try {
            Account acc = selectAccount("  Account Number: ");
            System.out.printf("  Current Balance: ₹%,.2f%n", acc.getBalance());
            double amt = Validator.readAmount("  Amount to deposit: ₹");
            Transaction txn = acc.deposit(amt);
            Display.success(String.format("Deposited ₹%,.2f  |  New Balance: ₹%,.2f", amt, acc.getBalance()));
            System.out.println(txn);
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void withdraw() {
        Display.section("Withdraw Funds");
        try {
            Account acc = selectAccount("  Account Number: ");
            System.out.printf("  Current Balance: ₹%,.2f%n", acc.getBalance());
            double amt = Validator.readAmount("  Amount to withdraw: ₹");
            Transaction txn = acc.withdraw(amt);
            Display.success(String.format("Withdrawn ₹%,.2f  |  New Balance: ₹%,.2f", amt, acc.getBalance()));
            System.out.println(txn);
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void transfer() {
        Display.section("Fund Transfer");
        try {
            Account src   = selectAccount("  Source Account     : ");
            System.out.printf("  Available Balance: ₹%,.2f%n", src.getBalance());
            String dstNo  = Validator.readLine("  Destination Account: ").toUpperCase();
            double amt    = Validator.readAmount("  Amount to transfer: ₹");
            if (Validator.confirm("Transfer ₹" + String.format("%,.2f", amt)
                + " from " + src.getAccountNumber() + " to " + dstNo + "?")) {
                bank.transfer(src.getAccountNumber(), dstNo, amt);
                Display.success(String.format("Transfer successful! New balance: ₹%,.2f", src.getBalance()));
            }
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void applyInterest() {
        Display.section("Apply Interest");
        try {
            Account acc = selectAccount("  Account Number: ");
            Transaction txn = acc.applyInterest();
            Display.success(String.format("Interest applied! New Balance: ₹%,.2f", acc.getBalance()));
            System.out.println(txn);
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void viewStatement() {
        Display.section("Account Statement");
        try {
            Account acc = selectAccount("  Account Number: ");
            acc.printStatement();
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void breakFD() {
        Display.section("Break Fixed Deposit");
        try {
            String accNo = Validator.readLine("  FD Account Number: ").toUpperCase();
            Account acc = currentCustomer.getAccount(accNo);
            if (!(acc instanceof FixedDepositAccount fd)) {
                Display.error("Selected account is not a Fixed Deposit."); Display.pressEnter(); return;
            }
            System.out.println(fd.getSummary());
            if (Validator.confirm("Break this FD? Funds will be returned to you.")) {
                double returned = fd.breakFD();
                currentCustomer.removeAccount(accNo);
                Display.success(String.format("FD broken. ₹%,.2f returned.", returned));
            }
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PROFILE
    // ═══════════════════════════════════════════════════════════════════════
    static void viewProfile() {
        Display.section("My Profile");
        System.out.println(currentCustomer.getProfile());
        Display.pressEnter();
    }

    static void updateProfile() {
        String choice = Display.menu("Field to Update", "Name", "Email", "Phone", "Address");
        try {
            switch (choice) {
                case "1" -> currentCustomer.setName(Validator.readValidated("  New Name    : ", Validator::validateName));
                case "2" -> currentCustomer.setEmail(Validator.readValidated("  New Email   : ", Validator::validateEmail));
                case "3" -> currentCustomer.setPhone(Validator.readValidated("  New Phone   : ", Validator::validatePhone));
                case "4" -> currentCustomer.setAddress(Validator.readLine("  New Address : "));
                default  -> { return; }
            }
            Display.success("Profile updated successfully.");
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    static void changePin() {
        Display.section("Change PIN");
        try {
            String old  = Validator.readLine("  Current PIN : ");
            String neo  = Validator.readValidated("  New PIN     : ", Validator::validatePin);
            String conf = Validator.readLine("  Confirm PIN : ");
            if (!neo.equals(conf)) { Display.error("PINs do not match."); Display.pressEnter(); return; }
            currentCustomer.changePin(old, neo);
            Display.success("PIN changed successfully.");
        } catch (Exception e) { Display.error(e.getMessage()); }
        Display.pressEnter();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MENUS
    // ═══════════════════════════════════════════════════════════════════════
    static void transactionsMenu() {
        while (true) {
            String c = Display.menu("Transactions",
                "Deposit", "Withdraw", "Fund Transfer",
                "Apply Interest", "View Statement", "Break Fixed Deposit");
            switch (c) {
                case "1" -> deposit();
                case "2" -> withdraw();
                case "3" -> transfer();
                case "4" -> applyInterest();
                case "5" -> viewStatement();
                case "6" -> breakFD();
                case "0" -> { return; }
            }
        }
    }

    static void accountsMenu() {
        while (true) {
            String c = Display.menu("Account Management",
                "Open New Account", "View My Accounts", "Close Account");
            switch (c) {
                case "1" -> openAccount();
                case "2" -> viewAccounts();
                case "3" -> closeAccount();
                case "0" -> { return; }
            }
        }
    }

    static void profileMenu() {
        while (true) {
            String c = Display.menu("Profile & Settings",
                "View Profile", "Update Profile", "Change PIN");
            switch (c) {
                case "1" -> viewProfile();
                case "2" -> updateProfile();
                case "3" -> changePin();
                case "0" -> { return; }
            }
        }
    }

    static void dashboard() {
        while (true) {
            String c = Display.menu(
                "Dashboard — " + currentCustomer.getName()
                + "  [" + currentCustomer.getCustomerId() + "]",
                "Account Management", "Transactions",
                "Profile & Settings", "Bank Summary", "Logout");
            switch (c) {
                case "1" -> accountsMenu();
                case "2" -> transactionsMenu();
                case "3" -> profileMenu();
                case "4" -> { Display.section("Bank Summary"); System.out.println(bank.getSummary()); Display.pressEnter(); }
                case "5", "0" -> { logout(); return; }
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ═══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Seed demo customer
        try {
            Customer demo = bank.registerCustomer(
                "Demo User", "demo@bank.com", "9876543210",
                "123 Demo Street, Bengaluru", "1990-01-01", "1234");
            bank.openSavingsAccount(demo, 5000);
            bank.openCheckingAccount(demo, 2000, 10000);
        } catch (Exception ignored) {}

        while (true) {
            Display.banner();
            String c = Display.menu("Welcome",
                "Login", "Register New Customer", "Bank Summary");
            switch (c) {
                case "1" -> { login(); if (currentCustomer != null) dashboard(); }
                case "2" -> register();
                case "3" -> { Display.section("Bank Summary"); System.out.println(bank.getSummary()); Display.pressEnter(); }
                case "0" -> { System.out.println("\n  Thank you for using BANK. Goodbye!\n"); return; }
            }
        }
    }
}
