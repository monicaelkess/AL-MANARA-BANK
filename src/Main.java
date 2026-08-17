import java.util.NoSuchElementException;
import java.util.Scanner;


public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        printWelcomeBanner();
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose an option: ");
                switch (choice) {
                    case 1 -> registerCustomerFlow();
                    case 2 -> openAccountFlow();
                    case 3 -> depositFlow();
                    case 4 -> withdrawFlow();
                    case 5 -> transferFlow();
                    case 6 -> displayCustomerAccountsFlow();
                    case 7 -> displayAllAccountsFlow();
                    case 8 -> searchAccountByNumberFlow();
                    case 9 -> searchAccountsByTypeFlow();
                    case 10 -> closeAccountFlow();
                    case 0 -> {
                        System.out.println("\nThank you for banking with Al Manara Bank. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid menu option. Please choose a number between 0 and 10.");
                }
            }
        } catch (NoSuchElementException | IllegalStateException e) {
            System.out.println("\nInput stream ended. Shutting down. Goodbye!");
        } finally {
            scanner.close();
        }
    }
  private static void printWelcomeBanner() {
        System.out.println("==================================================");
        System.out.println("      AL MANARA BANK - Branch Console System");
        System.out.println("==================================================");
        System.out.println("System configuration in effect:");
        System.out.println("  Savings min opening balance      : 100.00");
        System.out.println("  Current min opening balance      : 250.00");
        System.out.println("  Fixed Deposit min opening balance: 1000.00");
        System.out.println("  Savings annual interest rate     : 2.00%");
        System.out.println("  Current overdraft limit          : 1000.00");
        System.out.println("  Fixed Deposit interest            : 4% (<=6m) / 6% (<=12m) / 8% (>12m)");
        System.out.println("  Tier monthly fees   -> STANDARD: 0.00 | SILVER: 5.00  | GOLD: 10.00");
        System.out.println("  Tier interest bonus -> STANDARD: 0%    | SILVER: 0.5% | GOLD: 1%");
        System.out.println("==================================================");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println(" 1  Register New Customer");
        System.out.println(" 2  Open New Account");
        System.out.println(" 3  Deposit Money");
        System.out.println(" 4  Withdraw Money");
        System.out.println(" 5  Transfer Between Accounts");
        System.out.println(" 6  Display Customer Accounts");
        System.out.println(" 7  Display All Branch Accounts");
        System.out.println(" 8  Search Account by Number");
        System.out.println(" 9  Search Accounts by Type");
        System.out.println("10  Close an Account");
        System.out.println(" 0  Exit");
        System.out.println("--------------------------------------------");
    }
  private static void registerCustomerFlow() {
        System.out.println("\n-- Register New Customer --");
        String name = readLine("Full name: ");
        String nationalId = readLine("National ID: ");
        String phone = readLine("Phone number (optional, press Enter to skip): ");
        CustomerTier tier = readTier();

        TransactionResult result = bank.registerCustomer(name, nationalId, phone, tier);
        printResult(result);
    }

    private static CustomerTier readTier() {
        while (true) {
            System.out.println("Customer tier: 1) STANDARD  2) SILVER  3) GOLD");
            int choice = readInt("Choose tier: ");
            switch (choice) {
                case 1 -> { return CustomerTier.STANDARD; }
                case 2 -> { return CustomerTier.SILVER; }
                case 3 -> { return CustomerTier.GOLD; }
                default -> System.out.println("Invalid tier choice. Please enter 1, 2, or 3.");
            }
        }
    }

       private static void openAccountFlow() {
        System.out.println("\n-- Open New Account --");
        int customerId = readInt("Customer ID: ");
        if (bank.findCustomerById(customerId) == null) {
            System.out.println("No customer found with ID " + customerId + ". Account not created.");
            return;
        }

        AccountType type = readAccountType();
        double openingBalance = readNonNegativeDouble("Opening balance: ");

        Integer duration = null;
        if (type == AccountType.FIXED_DEPOSIT) {
            duration = readInt("Duration in months: ");
        }

        TransactionResult result = bank.openAccount(customerId, type, openingBalance, duration);
        printResult(result);
    }

    private static AccountType readAccountType() {
        while (true) {
            System.out.println("Account type: 1) Savings  2) Current  3) Fixed Deposit");
            int choice = readInt("Choose type: ");
            switch (choice) {
                case 1 -> { return AccountType.SAVINGS; }
                case 2 -> { return AccountType.CURRENT; }
                case 3 -> { return AccountType.FIXED_DEPOSIT; }
                default -> System.out.println("Invalid account type. Please enter 1, 2, or 3.");
            }
        }
    }
    private static void depositFlow() {
        System.out.println("\n-- Deposit Money --");
        String accountNumber = readLine("Account number: ");
        double amount = readPositiveDouble("Deposit amount: ");
        printResult(bank.deposit(accountNumber, amount));
    }

       private static void withdrawFlow() {
        System.out.println("\n-- Withdraw Money --");
        String accountNumber = readLine("Account number: ");
        double amount = readPositiveDouble("Withdrawal amount: ");
        printResult(bank.withdraw(accountNumber, amount));
    }

     private static void transferFlow() {
        System.out.println("\n-- Transfer Between Accounts --");
        String source = readLine("Source account number: ");
        String destination = readLine("Destination account number: ");
        double amount = readPositiveDouble("Transfer amount: ");
        printResult(bank.transfer(source, destination, amount));
    }
    private static void displayCustomerAccountsFlow() {
        System.out.println("\n-- Display Customer Accounts --");
        int customerId = readInt("Customer ID: ");
        Customer customer = bank.findCustomerById(customerId);
        if (customer == null) {
            System.out.println("No customer found with ID " + customerId + ".");
            return;
        }
        System.out.println(customer);

        Account[] accounts = bank.getAccountsForCustomer(customerId);
        if (accounts.length == 0) {
            System.out.println("This customer has no accounts yet.");
            return;
        }

        double totalBalance = 0;
        for (Account account : accounts) {
            System.out.println("----------------------------------");
            account.displayCommonInfo();
            account.displayTypeSpecificInfo();
            totalBalance += account.getBalance();
        }
        System.out.println("----------------------------------");
        System.out.printf("Combined balance across all accounts: %.2f%n", totalBalance);
    }

        private static void displayAllAccountsFlow() {
        System.out.println("\n-- All Branch Accounts --");
        Account[] accounts = bank.getAllAccounts();
        if (accounts.length == 0) {
            System.out.println("There are no accounts registered at the branch yet.");
            return;
        }
        System.out.printf("%-10s %-20s %-14s %12s %-8s %5s%n",
                "Acc.No", "Owner", "Type", "Balance", "Status", "Txns");
        for (Account account : accounts) {
            Customer owner = bank.findCustomerById(account.getOwnerCustomerId());
            String ownerName = (owner != null) ? owner.getFullName() : "Unknown";
            System.out.printf("%-10s %-20s %-14s %12.2f %-8s %5d%n",
                    account.getAccountNumber(), ownerName, account.getType(),
                    account.getBalance(), account.getStatus(), account.getTransactionCount());
        }
    }

       private static void searchAccountByNumberFlow() {
        System.out.println("\n-- Search Account by Number --");
        String accountNumber = readLine("Account number: ");
        Account account = bank.findAccountByNumber(accountNumber);
        if (account == null) {
            System.out.println("No account found with number " + accountNumber + ".");
            return;
        }
        account.displayCommonInfo();
        account.displayTypeSpecificInfo();
    }

       private static void searchAccountsByTypeFlow() {
        System.out.println("\n-- Search Accounts by Type --");
        AccountType type = readAccountType();
        Account[] accounts = bank.getAccountsByType(type);
        if (accounts.length == 0) {
            System.out.println("No accounts of type " + type + " were found.");
            return;
        }
        double totalBalance = 0;
        for (Account account : accounts) {
            System.out.println("----------------------------------");
            account.displayCommonInfo();
            totalBalance += account.getBalance();
        }
        System.out.println("----------------------------------");
        System.out.println("Matching accounts: " + accounts.length);
        System.out.printf("Combined balance: %.2f%n", totalBalance);
    }
     private static void closeAccountFlow() {
        System.out.println("\n-- Close an Account --");
        String accountNumber = readLine("Account number: ");
        printResult(bank.closeAccount(accountNumber));
    }

     private static void printResult(TransactionResult result) {
        System.out.println(result.isSuccess() ? "[OK] " + result.getMessage()
                                                : "[REJECTED] " + result.getMessage());
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

      private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

      private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

       private static double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
