public class FixedDepositAccount extends Account {

    private final double interestRate;
    private final int durationMonths;
    private int monthsElapsed;

    public FixedDepositAccount(String accountNumber, int ownerCustomerId,
                                double openingBalance, double interestRate, int durationMonths) {
        super(accountNumber, ownerCustomerId, openingBalance);
        this.interestRate = interestRate;
        this.durationMonths = durationMonths;
        this.monthsElapsed = 0;
    }

    public boolean isMatured() {
        return monthsElapsed >= durationMonths;
    }

    public int getMonthsRemaining() {
        int remaining = durationMonths - monthsElapsed;
        return Math.max(remaining, 0);
    }

    @Override
    public TransactionResult withdraw(double amount) {
        TransactionResult statusCheck = checkUsable();
        if (statusCheck != null) return statusCheck;

        TransactionResult amountCheck = validateWithdrawAmount(amount);
        if (amountCheck != null) return amountCheck;

        if (!isMatured()) {
            return TransactionResult.fail(String.format(
                    "Withdrawal rejected: this fixed deposit has not matured yet. " +
                    "Months remaining: %d", getMonthsRemaining()));
        }

        if (balance - amount < 0) {
            return TransactionResult.fail(String.format(
                    "Withdrawal rejected: amount exceeds available balance. " +
                    "Current balance: %.2f, requested: %.2f", balance, amount));
        }

        balance -= amount;
        transactionCount++;
        return TransactionResult.ok(String.format(
                "Withdrawal successful. New balance: %.2f", balance));
    }

    @Override
    public AccountType getType() {
        return AccountType.FIXED_DEPOSIT;
    }

    @Override
    public void displayTypeSpecificInfo() {
        System.out.printf("Interest Rate : %.2f%%%n", interestRate * 100);
        System.out.printf("Duration (months) : %d%n", durationMonths);
        System.out.printf("Months Elapsed : %d%n", monthsElapsed);
        System.out.printf("Matured : %s%n", isMatured() ? "Yes" : "No (" + getMonthsRemaining() + " month(s) remaining)");
    }

    public double getInterestRate() {
        return interestRate;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public int getMonthsElapsed() {
        return monthsElapsed;
    }

    public void advanceMonth() {
        if (monthsElapsed < durationMonths) {
            monthsElapsed++;
        }
    }
}
