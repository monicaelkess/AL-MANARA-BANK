public class CurrentAccount extends Account {

    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, int ownerCustomerId,
                           double openingBalance, double overdraftLimit) {
        super(accountNumber, ownerCustomerId, openingBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public TransactionResult withdraw(double amount) {
        TransactionResult statusCheck = checkUsable();
        if (statusCheck != null) return statusCheck;

        TransactionResult amountCheck = validateWithdrawAmount(amount);
        if (amountCheck != null) return amountCheck;

        double resultingBalance = balance - amount;
        if (resultingBalance < -overdraftLimit) {
            return TransactionResult.fail(String.format(
                    "Withdrawal rejected: would exceed the overdraft limit of %.2f. " +
                    "Current balance: %.2f, requested: %.2f", overdraftLimit, balance, amount));
        }

        balance = resultingBalance;
        transactionCount++;
        return TransactionResult.ok(String.format(
                "Withdrawal successful. New balance: %.2f", balance));
    }

    @Override
    public AccountType getType() {
        return AccountType.CURRENT;
    }

    @Override
    public void displayTypeSpecificInfo() {
        System.out.printf("Overdraft Limit : %.2f%n", overdraftLimit);
        System.out.printf("Currently using overdraft : %s%n", (balance < 0) ? "Yes" : "No");
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }
}
