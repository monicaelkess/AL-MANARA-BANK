public class Bank {

    private static final int MAX_CUSTOMERS = 500;
    private static final int MAX_ACCOUNTS = 1000;

    private static final double SAVINGS_MIN_OPENING_BALANCE = 100.0;
    private static final double CURRENT_MIN_OPENING_BALANCE = 250.0;
    private static final double FIXED_DEPOSIT_MIN_OPENING_BALANCE = 1000.0;

    private static final double SAVINGS_ANNUAL_INTEREST_RATE = 0.02;
    private static final double CURRENT_OVERDRAFT_LIMIT = 1000.0;
    private static final double FD_RATE_SHORT = 0.04;
    private static final double FD_RATE_MEDIUM = 0.06;
    private static final double FD_RATE_LONG = 0.08;


    private final Customer[] customers = new Customer[MAX_CUSTOMERS];
    private int customerCount = 0;

    private final Account[] accounts = new Account[MAX_ACCOUNTS];
    private int accountCount = 0;


    private int nextCustomerId = 1001;
    private int nextAccountSequence = 5001;
    public TransactionResult registerCustomer(String fullName, String nationalId,
                                               String phoneNumber, CustomerTier tier) {
        if (customerCount >= MAX_CUSTOMERS) {
            return TransactionResult.fail("Cannot register customer: storage is full.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return TransactionResult.fail("Full name cannot be empty.");
        }
        if (nationalId == null || nationalId.trim().isEmpty()) {
            return TransactionResult.fail("National ID cannot be empty.");
        }
        if (findCustomerByNationalId(nationalId) != null) {
            return TransactionResult.fail("A customer with this National ID is already registered.");
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            if (!phoneNumber.matches("\\d{7,15}")) {
                return TransactionResult.fail("Phone number must contain only digits and be 7-15 digits long.");
            }
        }

        int newId = nextCustomerId++;
        Customer customer = new Customer(newId, fullName.trim(), nationalId.trim(),
                phoneNumber == null ? "" : phoneNumber.trim(), tier);
        customers[customerCount++] = customer;

        return TransactionResult.ok("Customer registered successfully. Customer ID: " + newId);
    }

    public TransactionResult openAccount(int customerId, AccountType type,
                                          double openingBalance, Integer fixedDepositDurationMonths) {
        if (accountCount >= MAX_ACCOUNTS) {
            return TransactionResult.fail("Cannot open account: storage is full.");
        }
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            return TransactionResult.fail("No customer found with ID " + customerId + ". Account not created.");
        }

        double minOpeningBalance = switch (type) {
            case SAVINGS -> SAVINGS_MIN_OPENING_BALANCE;
            case CURRENT -> CURRENT_MIN_OPENING_BALANCE;
            case FIXED_DEPOSIT -> FIXED_DEPOSIT_MIN_OPENING_BALANCE;
        };
        if (openingBalance < minOpeningBalance) {
            return TransactionResult.fail(String.format(
                    "Opening balance must be at least %.2f for a %s account. Account not created.",
                    minOpeningBalance, type));
        }

        if (type == AccountType.FIXED_DEPOSIT) {
            if (fixedDepositDurationMonths == null || fixedDepositDurationMonths <= 0) {
                return TransactionResult.fail("Duration (in months) must be a positive number for a Fixed Deposit account.");
            }
        }

        String accountNumber = "ACC" + (nextAccountSequence++);
        Account account = switch (type) {
            case SAVINGS -> new SavingsAccount(accountNumber, customerId, openingBalance, SAVINGS_ANNUAL_INTEREST_RATE);
            case CURRENT -> new CurrentAccount(accountNumber, customerId, openingBalance, CURRENT_OVERDRAFT_LIMIT);
            case FIXED_DEPOSIT -> new FixedDepositAccount(accountNumber, customerId, openingBalance,
                    pickFixedDepositRate(fixedDepositDurationMonths), fixedDepositDurationMonths);
        };

        accounts[accountCount++] = account;
        boolean linked = customer.addAccountNumber(accountNumber);
        if (!linked) {
            return TransactionResult.fail("Account created (" + accountNumber +
                    ") but could not be linked: customer has reached the maximum number of accounts.");
        }

        return TransactionResult.ok("Account opened successfully. Account Number: " + accountNumber);
    }

    private double pickFixedDepositRate(int durationMonths) {
        if (durationMonths <= 6) return FD_RATE_SHORT;
        if (durationMonths <= 12) return FD_RATE_MEDIUM;
        return FD_RATE_LONG;
    }

    public TransactionResult deposit(String accountNumber, double amount) {
        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            return TransactionResult.fail("No account found with number " + accountNumber + ".");
        }
        return account.deposit(amount);
    }

       public TransactionResult withdraw(String accountNumber, double amount) {
        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            return TransactionResult.fail("No account found with number " + accountNumber + ".");
        }
        return account.withdraw(amount);
    }

        public TransactionResult transfer(String sourceAccountNumber, String destAccountNumber, double amount) {
        if (sourceAccountNumber.equalsIgnoreCase(destAccountNumber)) {
            return TransactionResult.fail("Source and destination accounts must be different.");
        }
        Account source = findAccountByNumber(sourceAccountNumber);
        if (source == null) {
            return TransactionResult.fail("Source account " + sourceAccountNumber + " not found.");
        }
        Account destination = findAccountByNumber(destAccountNumber);
        if (destination == null) {
            return TransactionResult.fail("Destination account " + destAccountNumber + " not found.");
        }

        TransactionResult withdrawResult = source.withdraw(amount);
        if (!withdrawResult.isSuccess()) {
            return TransactionResult.fail("Transfer failed: " + withdrawResult.getMessage());
        }

        TransactionResult depositResult = destination.deposit(amount);
        if (!depositResult.isSuccess()) {
            source.refund(amount);
            return TransactionResult.fail("Transfer failed: " + depositResult.getMessage() +
                    " Funds have been restored to the source account.");
        }

        return TransactionResult.ok(String.format(
                "Transfer successful. %.2f moved from %s to %s.", amount, sourceAccountNumber, destAccountNumber));
    }

        public Customer findCustomerById(int customerId) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].getCustomerId() == customerId) {
                return customers[i];
            }
        }
        return null;
    }

    public Account[] getAccountsForCustomer(int customerId) {
        Account[] buffer = new Account[accountCount];
        int found = 0;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getOwnerCustomerId() == customerId) {
                buffer[found++] = accounts[i];
            }
        }
        Account[] result = new Account[found];
        System.arraycopy(buffer, 0, result, 0, found);
        return result;
    }
    public Account[] getAllAccounts() {
        Account[] result = new Account[accountCount];
        System.arraycopy(accounts, 0, result, 0, accountCount);
        return result;
    }
   public Account findAccountByNumber(String accountNumber) {
        if (accountNumber == null) return null;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getAccountNumber().equalsIgnoreCase(accountNumber.trim())) {
                return accounts[i];
            }
        }
        return null;
    }

        public Account[] getAccountsByType(AccountType type) {
        Account[] buffer = new Account[accountCount];
        int found = 0;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getType() == type) {
                buffer[found++] = accounts[i];
            }
        }
        Account[] result = new Account[found];
        System.arraycopy(buffer, 0, result, 0, found);
        return result;
    }
    public TransactionResult closeAccount(String accountNumber) {
        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            return TransactionResult.fail("No account found with number " + accountNumber + ".");
        }
        if (account.getStatus() == AccountStatus.CLOSED) {
            return TransactionResult.fail("Account " + accountNumber + " is already closed.");
        }
        if (account.getBalance() != 0.0) {
            return TransactionResult.fail(String.format(
                    "Account cannot be closed: balance must be exactly 0 (current balance: %.2f).",
                    account.getBalance()));
        }
        if (account instanceof FixedDepositAccount fd && !fd.isMatured()) {
            return TransactionResult.fail("Account cannot be closed: fixed deposit is still locked. " +
                    "Months remaining: " + fd.getMonthsRemaining());
        }

        account.setStatus(AccountStatus.CLOSED);
        Customer owner = findCustomerById(account.getOwnerCustomerId());
        if (owner != null) {
            owner.decrementAccountCount();
        }
        return TransactionResult.ok("Account " + accountNumber + " closed successfully.");
    }
    public Customer findCustomerByNationalId(String nationalId) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].getNationalId().equalsIgnoreCase(nationalId)) {
                return customers[i];
            }
        }
        return null;
    }

    public int getCustomerCount() {
        return customerCount;
    }

    public int getAccountCount() {
        return accountCount;
    }
}
