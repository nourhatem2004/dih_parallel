package rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * RMI Bank Client - CLI Version
 * Provides a command-line interface for banking operations
 */
public class BankRMIClient {

    private static final String SERVER_HOST = "localhost";
    private static final int RMI_PORT = 1099;
    private static final String BANK_SERVICE_NAME = "BankService";
    private static final String TRANSACTION_SERVICE_NAME = "TransactionService";

    private BankService bankService;
    private TransactionService transactionService;
    private String currentUser;
    private Scanner scanner;

    public BankRMIClient() {
        scanner = new Scanner(System.in);

        try {
            // Connect to RMI registry
            Registry registry = LocateRegistry.getRegistry(SERVER_HOST, RMI_PORT);
            bankService = (BankService) registry.lookup(BANK_SERVICE_NAME);
            transactionService = (TransactionService) registry.lookup(TRANSACTION_SERVICE_NAME);
            System.out.println("Connected to RMI Bank Server");
            System.out.println("========================================\n");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            System.exit(1);
        }
    }

    private void start() {
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showLoginMenu() {
        System.out.println("\n=== RMI Bank Client ===");
        System.out.println("1. Login");
        System.out.println("2. Create Account");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleCreateAccount();
                break;
            case "3":
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private void handleLogin() {
        System.out.print("\nUsername: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Username and password cannot be empty.");
            return;
        }

        try {
            if (bankService.authenticate(username, password)) {
                currentUser = username;
                System.out.println("\nLogin successful! Welcome, " + username + "!");
            } else {
                System.out.println("Error: Invalid credentials.");
            }
        } catch (RemoteException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private void handleCreateAccount() {
        System.out.print("\nNew Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Confirm Password: ");
        String confirmPassword = scanner.nextLine().trim();
        System.out.print("Initial Balance: ");
        String balanceStr = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Username and password cannot be empty.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            System.out.println("Error: Passwords do not match.");
            return;
        }

        try {
            double initialBalance = Double.parseDouble(balanceStr);
            if (bankService.createAccount(username, password, initialBalance)) {
                System.out.println("\nAccount created successfully! You can now login.");
            } else {
                System.out.println("Error: Failed to create account. Username may already exist.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid balance amount.");
        } catch (RemoteException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== Main Menu (User: " + currentUser + ") ===");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. View Transaction History");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                handleCheckBalance();
                break;
            case "2":
                handleDeposit();
                break;
            case "3":
                handleWithdraw();
                break;
            case "4":
                handleTransfer();
                break;
            case "5":
                handleViewHistory();
                break;
            case "6":
                handleLogout();
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private void handleCheckBalance() {
        try {
            double balance = bankService.getBalance(currentUser);
            System.out.println("\nCurrent Balance: $" + String.format("%.2f", balance));
        } catch (RemoteException e) {
            System.err.println("Error retrieving balance: " + e.getMessage());
        }
    }

    private void handleDeposit() {
        System.out.print("\nEnter deposit amount: $");
        String amountStr = scanner.nextLine().trim();

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: Amount must be positive.");
                return;
            }

            double newBalance = bankService.deposit(currentUser, amount);
            System.out.println("Deposit successful!");
            System.out.println("New Balance: $" + String.format("%.2f", newBalance));
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount.");
        } catch (RemoteException e) {
            System.err.println("Error processing deposit: " + e.getMessage());
        }
    }

    private void handleWithdraw() {
        System.out.print("\nEnter withdrawal amount: $");
        String amountStr = scanner.nextLine().trim();

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: Amount must be positive.");
                return;
            }

            double newBalance = bankService.withdraw(currentUser, amount);
            if (newBalance == -1) {
                System.out.println("Error: Insufficient funds.");
            } else {
                System.out.println("Withdrawal successful!");
                System.out.println("New Balance: $" + String.format("%.2f", newBalance));
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount.");
        } catch (RemoteException e) {
            System.err.println("Error processing withdrawal: " + e.getMessage());
        }
    }

    private void handleTransfer() {
        System.out.print("\nRecipient Username: ");
        String recipient = scanner.nextLine().trim();
        System.out.print("Transfer Amount: $");
        String amountStr = scanner.nextLine().trim();

        if (recipient.isEmpty()) {
            System.out.println("Error: Recipient username cannot be empty.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: Amount must be positive.");
                return;
            }

            if (bankService.transfer(currentUser, recipient, amount)) {
                System.out.println("Transfer successful!");
                System.out.println("$" + String.format("%.2f", amount) + " sent to " + recipient);
                double newBalance = bankService.getBalance(currentUser);
                System.out.println("New Balance: $" + String.format("%.2f", newBalance));
            } else {
                System.out.println("Error: Transfer failed. Check if you have sufficient funds.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount.");
        } catch (RemoteException e) {
            System.err.println("Error processing transfer: " + e.getMessage());
        }
    }

    private void handleViewHistory() {
        try {
            List<String> transactions = transactionService.getTransactionHistory(currentUser);
            System.out.println("\n=== Transaction History ===");
            if (transactions.isEmpty()) {
                System.out.println("No transactions yet.");
            } else {
                for (int i = 0; i < transactions.size(); i++) {
                    System.out.println((i + 1) + ". " + transactions.get(i));
                }
            }
        } catch (RemoteException e) {
            System.err.println("Error loading transaction history: " + e.getMessage());
        }
    }

    private void handleLogout() {
        System.out.println("\nLogging out...");
        currentUser = null;
        System.out.println("Logout successful.");
    }

    public static void main(String[] args) {
        BankRMIClient client = new BankRMIClient();
        client.start();
    }
}
