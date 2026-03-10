package models;

/**
 * Checking (Current) Account — no interest, overdraft facility.
 * Demonstrates: Inheritance + Polymorphism
 */
public class CheckingAccount extends Account {

    public static final double DEFAULT_OVERDRAFT = 10_000.0;

    private final double overdraftLimit;

    public CheckingAccount(String ownerId, double initialDeposit, double overdraftLimit) {
        super(ownerId, initialDeposit);
        this.overdraftLimit = overdraftLimit;
    }

    // ── Polymorphic overrides ─────────────────────────────────────────────
    @Override public String getAccountType()    { return "Checking Account"; }
    @Override public double getInterestRate()   { return 0.0; }
    @Override public double getMinimumBalance() { return -overdraftLimit; }  // overdraft = negative minimum

    public double getOverdraftLimit() { return overdraftLimit; }

    @Override
    public String getSummary() {
        return super.getSummary() +
               String.format("%n  Overdraft   : ₹%,.2f limit", overdraftLimit);
    }
}
