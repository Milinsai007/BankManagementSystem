package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bank customer — extends Person with banking-specific data.
 * Demonstrates: Inheritance + Encapsulation
 */
public class Customer extends Person {

    private static int custCounter = 2000;

    private final String              customerId;
    private       String              address;
    private final String              dob;
    private       String              pin;
    private final Map<String, Account> accounts;
    private final LocalDateTime       registeredAt;

    public Customer(String name, String email, String phone,
                    String address, String dob, String pin) {
        super(name, email, phone);
        this.customerId   = "CUST" + (++custCounter);
        this.address      = address.trim();
        this.dob          = dob;
        this.pin          = pin;
        this.accounts     = new LinkedHashMap<>();
        this.registeredAt = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String              getCustomerId()  { return customerId; }
    public String              getAddress()     { return address; }
    public String              getDob()         { return dob; }
    public LocalDateTime       getRegisteredAt(){ return registeredAt; }
    public Map<String, Account> getAccounts()   { return Collections.unmodifiableMap(accounts); }

    public void setAddress(String address) {
        if (address == null || address.isBlank())
            throw new IllegalArgumentException("Address cannot be empty.");
        this.address = address.trim();
    }

    // ── PIN management ────────────────────────────────────────────────────
    public boolean verifyPin(String pin)  { return this.pin.equals(pin); }

    public void changePin(String oldPin, String newPin) {
        if (!verifyPin(oldPin))   throw new SecurityException("Incorrect current PIN.");
        if (!newPin.matches("\\d{4}")) throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        this.pin = newPin;
    }

    // ── Account management ────────────────────────────────────────────────
    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    public Account getAccount(String accNo) {
        Account acc = accounts.get(accNo);
        if (acc == null)
            throw new IllegalArgumentException("Account " + accNo + " not found for this customer.");
        return acc;
    }

    public void removeAccount(String accNo) {
        if (!accounts.containsKey(accNo))
            throw new IllegalArgumentException("Account " + accNo + " not found.");
        accounts.remove(accNo);
    }

    // ── Display ───────────────────────────────────────────────────────────
    public String getProfile() {
        String accs = accounts.isEmpty() ? "None" : String.join(", ", accounts.keySet());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return String.format(
            "%n  Customer ID  : %s" +
            "%n  Name         : %s" +
            "%n  Email        : %s" +
            "%n  Phone        : %s" +
            "%n  Address      : %s" +
            "%n  Date of Birth: %s" +
            "%n  Member Since : %s" +
            "%n  Accounts     : %s",
            customerId, getName(), getEmail(), getPhone(),
            address, dob, registeredAt.format(fmt), accs);
    }
}
