package services;

import models.Account;
import models.CheckingAccount;
import models.Customer;
import models.FixedDepositAccount;
import models.SavingsAccount;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central bank service — manages all customers and accounts.
 * Demonstrates: Encapsulation (private stores), Service-layer design
 */
public class Bank {

    private final String                name;
    private final Map<String, Customer> customers;    // customerId  -> Customer
    private final Map<String, String>   emailIndex;   // email       -> customerId
    private final Map<String, Account>  allAccounts;  // accountNo   -> Account

    public Bank(String name) {
        this.name        = name;
        this.customers   = new HashMap<>();
        this.emailIndex  = new HashMap<>();
        this.allAccounts = new HashMap<>();
    }

    public String getName() { return name; }

    // ── Customer operations ───────────────────────────────────────────────
    public Customer registerCustomer(String name, String email, String phone,
                                     String address, String dob, String pin) {
        if (emailIndex.containsKey(email.toLowerCase()))
            throw new IllegalArgumentException("An account with this email already exists.");
        Customer cust = new Customer(name, email, phone, address, dob, pin);
        customers.put(cust.getCustomerId(), cust);
        emailIndex.put(email.toLowerCase(), cust.getCustomerId());
        return cust;
    }

    public Customer findByEmail(String email) {
        String cid = emailIndex.get(email.toLowerCase());
        if (cid == null) throw new IllegalArgumentException("No customer found with that email.");
        return customers.get(cid);
    }

    public Customer findById(String cid) {
        Customer c = customers.get(cid);
        if (c == null) throw new IllegalArgumentException("Customer ID " + cid + " not found.");
        return c;
    }

    public List<Customer> listCustomers() { return new ArrayList<>(customers.values()); }

    // ── Account operations ────────────────────────────────────────────────
    public SavingsAccount openSavingsAccount(Customer customer, double initialDeposit) {
        SavingsAccount acc = new SavingsAccount(customer.getCustomerId(), initialDeposit);
        customer.addAccount(acc);
        allAccounts.put(acc.getAccountNumber(), acc);
        return acc;
    }

    public CheckingAccount openCheckingAccount(Customer customer,
                                               double initialDeposit,
                                               double overdraft) {
        CheckingAccount acc = new CheckingAccount(customer.getCustomerId(), initialDeposit, overdraft);
        customer.addAccount(acc);
        allAccounts.put(acc.getAccountNumber(), acc);
        return acc;
    }

    public FixedDepositAccount openFDAccount(Customer customer,
                                             double principal, int tenure) {
        FixedDepositAccount acc = new FixedDepositAccount(customer.getCustomerId(), principal, tenure);
        customer.addAccount(acc);
        allAccounts.put(acc.getAccountNumber(), acc);
        return acc;
    }

    public Account getAccount(String accNo) {
        Account acc = allAccounts.get(accNo);
        if (acc == null) throw new IllegalArgumentException("Account " + accNo + " not found.");
        return acc;
    }

    public void closeAccount(Customer customer, String accNo) {
        Account acc = customer.getAccount(accNo);
        if (acc.getBalance() > 0)
            throw new IllegalStateException(
                String.format("Cannot close account with balance ₹%,.2f. Withdraw funds first.",
                              acc.getBalance()));
        acc.closeAccount();
        customer.removeAccount(accNo);
    }

    // ── Fund transfer ─────────────────────────────────────────────────────
    public void transfer(String fromAccNo, String toAccNo, double amount) {
        if (fromAccNo.equals(toAccNo))
            throw new IllegalArgumentException("Source and destination cannot be the same account.");
        Account src = getAccount(fromAccNo);
        Account dst = getAccount(toAccNo);
        src.transferOut(amount, "Transfer to " + toAccNo);
        dst.transferIn(amount, "Transfer from " + fromAccNo);
    }

    // ── Stats ─────────────────────────────────────────────────────────────
    public double totalDeposits() {
        return allAccounts.values().stream()
               .filter(Account::isActive)
               .mapToDouble(Account::getBalance).sum();
    }

    public long activeAccountCount() {
        return allAccounts.values().stream().filter(Account::isActive).count();
    }

    public String getSummary() {
        return String.format(
            "%n  Bank            : %s" +
            "%n  Total Customers : %d" +
            "%n  Active Accounts : %d" +
            "%n  Total Deposits  : ₹%,.2f",
            name, customers.size(), activeAccountCount(), totalDeposits());
    }
}
