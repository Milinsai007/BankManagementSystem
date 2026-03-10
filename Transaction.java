package models;

/**
 * Savings Account — earns interest, limited withdrawals per month.
 * Demonstrates: Inheritance + Polymorphism (overrides abstract methods)
 */
public class SavingsAccount extends Account {

    public static final double INTEREST_RATE    = 4.5;
    public static final double MINIMUM_BALANCE  = 1000.0;
    public static final int    MAX_WITHDRAWALS  = 5;

    private int withdrawalCount = 0;

    public SavingsAccount(String ownerId, double initialDeposit) {
        super(ownerId, initialDeposit);
    }

    // ── Polymorphic overrides ─────────────────────────────────────────────
    @Override public String getAccountType()    { return "Savings Account"; }
    @Override public double getInterestRate()   { return INTEREST_RATE; }
    @Override public double getMinimumBalance() { return MINIMUM_BALANCE; }

    @Override
    public Transaction withdraw(double amount) {
        if (withdrawalCount >= MAX_WITHDRAWALS)
            throw new IllegalStateException(
                "Monthly withdrawal limit (" + MAX_WITHDRAWALS + ") reached.");
        Transaction txn = super.withdraw(amount);
        withdrawalCount++;
        return txn;
    }

    public void resetMonthlyLimit()      { withdrawalCount = 0; }
    public int  getWithdrawalsRemaining(){ return MAX_WITHDRAWALS - withdrawalCount; }

    @Override
    public String getSummary() {
        return super.getSummary() +
               String.format("%n  Withdrawals : %d/%d this month",
                             withdrawalCount, MAX_WITHDRAWALS);
    }
}
