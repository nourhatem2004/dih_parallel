package rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of BankService and TransactionService
 * Handles all banking operations and transaction history
 */
public class BankServiceImpl extends UnicastRemoteObject implements BankService, TransactionService {

    private static final long serialVersionUID = 1L;
    private Map<String, Account> accounts;

    public BankServiceImpl() throws RemoteException {
        super();
        accounts = new HashMap<>();

        // Initialize with default accounts
        accounts.put("Linah", new Account("Linah", "pass123", 6000));
        accounts.put("Yasmina", new Account("Yasmina", "pass123", 5000));
        accounts.put("Ahmed", new Account("Ahmed", "pass123", 4000));

        System.out.println("BankService initialized with default accounts.");
    }

    // BankService methods

    @Override
    public synchronized boolean authenticate(String username, String password) throws RemoteException {
        Account account = accounts.get(username);
        if (account != null && account.getPassword().equals(password)) {
            System.out.println("Client " + username + " authenticated successfully.");
            return true;
        }
        System.out.println("Authentication failed for user: " + username);
        return false;
    }

    @Override
    public synchronized boolean createAccount(String username, String password, double initialBalance)
            throws RemoteException {
        if (accounts.containsKey(username)) {
            System.out.println("Account creation failed: Username already exists - " + username);
            return false;
        }

        if (initialBalance < 0) {
            System.out.println("Account creation failed: Invalid initial balance");
            return false;
        }

        accounts.put(username, new Account(username, password, initialBalance));
        System.out.println("New account created: " + username + " with balance: $" + initialBalance);
        return true;
    }

    @Override
    public synchronized double getBalance(String username) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }
        double balance = account.getBalance();
        System.out.println("Balance query for " + username + ": $" + balance);
        return balance;
    }

    @Override
    public synchronized double deposit(String username, double amount) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }

        if (amount <= 0) {
            throw new RemoteException("Invalid deposit amount");
        }

        account.deposit(amount);
        double newBalance = account.getBalance();
        System.out.println("Deposit: $" + amount + " to " + username + ". New balance: $" + newBalance);
        return newBalance;
    }

    @Override
    public synchronized double withdraw(String username, double amount) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }

        if (amount <= 0) {
            throw new RemoteException("Invalid withdrawal amount");
        }

        if (account.withdraw(amount)) {
            double newBalance = account.getBalance();
            System.out.println("Withdrawal: $" + amount + " from " + username + ". New balance: $" + newBalance);
            return newBalance;
        } else {
            System.out.println("Withdrawal failed for " + username + ": Insufficient funds");
            return -1;
        }
    }

    @Override
    public synchronized boolean transfer(String fromUsername, String toUsername, double amount) throws RemoteException {
        Account fromAccount = accounts.get(fromUsername);
        Account toAccount = accounts.get(toUsername);

        if (fromAccount == null) {
            throw new RemoteException("Sender account not found: " + fromUsername);
        }

        if (toAccount == null) {
            throw new RemoteException("Recipient account not found: " + toUsername);
        }

        if (amount <= 0) {
            throw new RemoteException("Invalid transfer amount");
        }

        if (fromAccount.withdraw(amount)) {
            toAccount.deposit(amount);
            String transferMsg = "Transfer: $" + amount + " from " + fromUsername + " to " + toUsername;
            System.out.println(transferMsg + ". " + fromUsername + " balance: $" + fromAccount.getBalance() +
                    ", " + toUsername + " balance: $" + toAccount.getBalance());

            // Add transfer transactions
            fromAccount.addTransaction(
                    "Transfer out: $" + amount + " to " + toUsername + ". New balance: $" + fromAccount.getBalance());
            toAccount.addTransaction(
                    "Transfer in: $" + amount + " from " + fromUsername + ". New balance: $" + toAccount.getBalance());

            return true;
        } else {
            System.out.println("Transfer failed: Insufficient funds in " + fromUsername + "'s account");
            return false;
        }
    }

    // TransactionService methods

    @Override
    public synchronized List<String> getTransactionHistory(String username) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }
        System.out.println("Transaction history requested for: " + username);
        return account.getTransactionList();
    }

    @Override
    public synchronized String getAccountInfo(String username) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }
        return "Username: " + username + "\nBalance: $" + account.getBalance();
    }

    @Override
    public synchronized void addTransaction(String username, String transaction) throws RemoteException {
        Account account = accounts.get(username);
        if (account == null) {
            throw new RemoteException("Account not found: " + username);
        }
        account.addTransaction(transaction);
    }
}
