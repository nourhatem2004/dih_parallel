package rmi;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private double balance;
    private List<String> transactionHistory;

    public Account(String username, String password, double balance) {
        this.username = username;
        this.password = password;
        this.balance = balance;
        this.transactionHistory = new ArrayList<>();
        addTransaction("Account created with initial balance: $" + balance);
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public synchronized void setBalance(double balance) {
        this.balance = balance;
    }

    public synchronized void deposit(double amount) {
        balance += amount;
        addTransaction("Deposit: $" + amount + ". New Balance: $" + balance);
    }

    public synchronized boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            addTransaction("Withdrawal: $" + amount + ". New Balance: $" + balance);
            return true;
        }
        return false;
    }

    public synchronized void addTransaction(String transaction) {
        transactionHistory.add(transaction);
    }

    public synchronized String getTransactionHistory() {
        StringBuilder sb = new StringBuilder();
        for (String transaction : transactionHistory) {
            sb.append(transaction).append("\n");
        }
        return sb.toString();
    }

    public synchronized List<String> getTransactionList() {
        return new ArrayList<>(transactionHistory);
    }
}
