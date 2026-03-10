package models;

/**
 * Fixed Deposit Account — highest interest, locked until broken.
 * Demonstrates: Inheritance + Polymorphism + additional business rules
 */
public class FixedDepositAccount extends Account {

    public static final double INTEREST_RATE   = 7.5;
    public static final double MINIMUM_BALANCE = 5000.0;

    private final int     tenureMonths;
    private       boolean locked;

    public FixedDepositAccount(String ownerId, double principal, int tenureMonths) {
        super(ownerId, 0);  // open with 0, then deposit principal
        if (principal < MINIMUM_BALANCE)
            throw new IllegalArgumentException(
                String.format("Minimum FD principal is ₹%,.2f.", MINIMUM_BALANCE));
        this.tenureMonths = tenureMonths;
        this.locked       = true;
        credit(principal, "FD principal deposit", TransactionType.DEPOSIT);
    }

    // ── Polymorphic overrides ─────────────────────────────────────────────
    @Override public String getAccountType()    { return "Fixed Deposit (" + tenureMonths + "m)"; }
    @Override public double getInterestRate()   { return INTEREST_RATE; }
    @Override public double getMinimumBalance() { return MINIMUM_BALANCE; }

    @Override
    public Transaction withdraw(double amount) {
        if (locked)
            throw new IllegalStateException("FD is locked. Use 'Break FD' to close it early.");
        return super.withdraw(amount);
    }

    /** Premature withdrawal — returns current balance and closes the account. */
    public double breakFD() {
        locked = false;
        double returned = getBalance();
        debit(returned, "Premature FD closure", TransactionType.WITHDRAWAL);
        closeAccount();
        return returned;
    }

    public boolean isLocked()        { return locked; }
    public int     getTenureMonths() { return tenureMonths; }

    @Override
    public String getSummary() {
        return super.getSummary() +
               String.format("%n  Tenure      : %d months  [%s]",
                             tenureMonths, locked ? "LOCKED" : "BROKEN");
    }
}
