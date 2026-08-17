
public class SavingsAccount extends Account {

    private final double annualInterestRate;
    private int monthlyWithdrawalCount;

    public SavingsAccount(String accountNumber, int ownerCustomerId,
                           double openingBalance, double annualInterestRate) {
        super(accountNumber, ownerCustomerId, openingBalance);
        this.annualInterestRate = annualInterestRate;
        this.monthlyWithdrawalCount = 0;
    }

    @Override
    public TransactionResult withdraw(double amount) {
        TransactionResult statusCheck = checkUsable();
        if (statusCheck != null) return statusCheck;

        TransactionResult amountCheck = validateWithdrawAmount(amount);
        if (amountCheck != null) return amountCheck;

        if (balance - amount < 0) {
            return TransactionResult.fail(String.format(
                    "Withdrawal rejected: a savings account balance cannot go below 0. " +
                    "Current balance: %.2f, requested: %.2f", balance, amount));
        }

        balance -= amount;
        transactionCount++;
        monthlyWithdrawalCount++;
        return TransactionResult.ok(String.format(
                "Withdrawal successful. New balance: %.2f", balance));
    }

    @Override
    public AccountType getType() {
        return AccountType.SAVINGS;
    }

    @Override
    public void displayTypeSpecificInfo() {
        System.out.printf("Annual Interest Rate : %.2f%%%n", annualInterestRate * 100);
        System.out.printf("Withdrawals this month : %d%n", monthlyWithdrawalCount);
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public int getMonthlyWithdrawalCount() {
        return monthlyWithdrawalCount;
    }

    public void resetMonthlyWithdrawalCount() {
        monthlyWithdrawalCount = 0;
    }
}
