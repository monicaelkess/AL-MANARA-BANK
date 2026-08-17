public class Customer {

    private static final int MAX_ACCOUNTS_PER_CUSTOMER = 20;

    private final int customerId;
    private String fullName;
    private String nationalId;
    private String phoneNumber;
    private CustomerTier tier;

    private final String[] accountNumbers = new String[MAX_ACCOUNTS_PER_CUSTOMER];
    private int accountCount = 0;

    public Customer(int customerId, String fullName, String nationalId,
                     String phoneNumber, CustomerTier tier) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.nationalId = nationalId;
        this.phoneNumber = phoneNumber;
        this.tier = tier;
    }

    public boolean addAccountNumber(String accountNumber) {
        if (accountCount >= MAX_ACCOUNTS_PER_CUSTOMER) {
            return false;
        }
        accountNumbers[accountCount] = accountNumber;
        accountCount++;
        return true;
    }


    public void decrementAccountCount() {
        if (accountCount > 0) {
            accountCount--;
        }
    }

    public String[] getAccountNumbers() {
        String[] copy = new String[accountCount];
        System.arraycopy(accountNumbers, 0, copy, 0, accountCount);
        return copy;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public CustomerTier getTier() {
        return tier;
    }

    public int getAccountCount() {
        return accountCount;
    }

    @Override
    public String toString() {
        String phoneDisplay = (phoneNumber == null || phoneNumber.isEmpty()) ? "N/A" : phoneNumber;
        return String.format("Customer ID: %d | Name: %s | National ID: %s | Phone: %s | Tier: %s | Open Accounts: %d",
                customerId, fullName, nationalId, phoneDisplay, tier, accountCount);
    }
}
