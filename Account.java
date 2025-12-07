public class Account {
    private String username;
    private String password;
    private double balance;
    private StringBuilder transactionHistory;

    public Account(String username, String password, double balance) {
        this.username = username;
        this.password = password;
        this.balance = balance;
        this.transactionHistory = new StringBuilder();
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
        transactionHistory.append(transaction).append("\n");
    }

    public synchronized String getTransactionHistory() {
        return transactionHistory.toString();
    }
}
