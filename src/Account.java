public abstract class Account {

    protected static final double MIN_TRANSACTION_AMOUNT = 1.0;

    private final String accountNumber;
    private final int ownerCustomerId;
    protected double balance;
    protected AccountStatus status;
    protected int transactionCount;

    protected Account(String accountNumber, int ownerCustomerId, double openingBalance) {
        this.accountNumber = accountNumber;
        this.ownerCustomerId = ownerCustomerId;
        this.balance = openingBalance;
        this.status = AccountStatus.ACTIVE;
        this.transactionCount = 0;
    }


    public TransactionResult deposit(double amount) {
        TransactionResult statusCheck = checkUsable();
        if (statusCheck != null) {
            return statusCheck;
        }
        if (amount < MIN_TRANSACTION_AMOUNT) {
            return TransactionResult.fail(
                    "Deposit amount must be at least " + MIN_TRANSACTION_AMOUNT + ".");
        }
        balance += amount;
        transactionCount++;
        return TransactionResult.ok(
                String.format("Deposit successful. New balance: %.2f", balance));
    }

    public abstract TransactionResult withdraw(double amount);

    public abstract AccountType getType();

    public abstract void displayTypeSpecificInfo();


    protected TransactionResult checkUsable() {
        if (status == AccountStatus.FROZEN) {
            return TransactionResult.fail("Account " + accountNumber + " is FROZEN. Transaction rejected.");
        }
        if (status == AccountStatus.CLOSED) {
            return TransactionResult.fail("Account " + accountNumber + " is CLOSED. Transaction rejected.");
        }
        return null;
    }

    protected TransactionResult validateWithdrawAmount(double amount) {
        if (amount < MIN_TRANSACTION_AMOUNT) {
            return TransactionResult.fail(
                    "Withdrawal amount must be at least " + MIN_TRANSACTION_AMOUNT + ".");
        }
        return null;
    }

    public void displayCommonInfo() {
        System.out.printf("Account Number : %s%n", accountNumber);
        System.out.printf("Owner Customer ID : %d%n", ownerCustomerId);
        System.out.printf("Type : %s%n", getType());
        System.out.printf("Balance : %.2f%n", balance);
        System.out.printf("Status : %s%n", status);
        System.out.printf("Transactions so far : %d%n", transactionCount);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public int getOwnerCustomerId() {
        return ownerCustomerId;
    }

    public double getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    void refund(double amount) {
        balance += amount;
    }
}
