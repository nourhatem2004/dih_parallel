package bankService;

import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import java.util.concurrent.ConcurrentHashMap;

@WebService(serviceName = "bank")
public class Bank {

    // Thread-safe in-memory account storage
    private static final ConcurrentHashMap<String, Double> accounts = new ConcurrentHashMap<>();

    // Pre-populate test accounts
    static {
        accounts.put("ACC001", 1000.00);
        accounts.put("ACC002", 2500.50);
        accounts.put("ACC003", 500.75);
        accounts.put("ACC004", 10000.00);
        accounts.put("ACC005", 750.25);
    }

    @WebMethod(operationName = "checkBalance")
    public double checkBalance(@WebParam(name = "accountId") String accountId) {
        Double balance = accounts.get(accountId);
        if (balance == null) {
            return -1.0; // Account not found indicator
        }
        return balance;
    }

    @WebMethod(operationName = "deposit")
    public String deposit(@WebParam(name = "accountId") String accountId,
                          @WebParam(name = "amount") double amount) {
        if (amount <= 0) {
            return "Error: Deposit amount must be positive.";
        }

        Double currentBalance = accounts.get(accountId);
        if (currentBalance == null) {
            // Create new account if it doesn't exist
            accounts.put(accountId, amount);
            return "Success: New account created. Deposited $" + String.format("%.2f", amount) + 
                   ". New balance: $" + String.format("%.2f", amount);
        }

        double newBalance = currentBalance + amount;
        accounts.put(accountId, newBalance);
        return "Success: Deposited $" + String.format("%.2f", amount) + 
               " to account " + accountId + ". New balance: $" + String.format("%.2f", newBalance);
    }

    @WebMethod(operationName = "withdraw")
    public String withdraw(@WebParam(name = "accountId") String accountId,
                           @WebParam(name = "amount") double amount) {
        if (amount <= 0) {
            return "Error: Withdrawal amount must be positive.";
        }

        Double currentBalance = accounts.get(accountId);
        if (currentBalance == null) {
            return "Error: Account '" + accountId + "' not found.";
        }

        if (currentBalance < amount) {
            return "Error: Insufficient funds. Current balance: $" + 
                   String.format("%.2f", currentBalance) + ", requested: $" + String.format("%.2f", amount);
        }

        double newBalance = currentBalance - amount;
        accounts.put(accountId, newBalance);
        return "Success: Withdrew $" + String.format("%.2f", amount) + 
               " from account " + accountId + ". New balance: $" + String.format("%.2f", newBalance);
    }

    @WebMethod(operationName = "transfer")
    public String transfer(@WebParam(name = "fromAccount") String fromAccount,
                           @WebParam(name = "toAccount") String toAccount,
                           @WebParam(name = "amount") double amount) {
        if (amount <= 0) {
            return "Error: Transfer amount must be positive.";
        }

        if (fromAccount.equals(toAccount)) {
            return "Error: Cannot transfer to the same account.";
        }

        Double fromBalance = accounts.get(fromAccount);
        if (fromBalance == null) {
            return "Error: Source account '" + fromAccount + "' not found.";
        }

        Double toBalance = accounts.get(toAccount);
        if (toBalance == null) {
            return "Error: Destination account '" + toAccount + "' not found.";
        }

        if (fromBalance < amount) {
            return "Error: Insufficient funds in source account. Balance: $" + 
                   String.format("%.2f", fromBalance) + ", requested: $" + String.format("%.2f", amount);
        }

        // Perform the transfer
        accounts.put(fromAccount, fromBalance - amount);
        accounts.put(toAccount, toBalance + amount);

        return "Success: Transferred $" + String.format("%.2f", amount) + 
               " from " + fromAccount + " to " + toAccount + 
               ". New balance (" + fromAccount + "): $" + String.format("%.2f", fromBalance - amount);
    }

    @WebMethod(operationName = "getAccountList")
    public String getAccountList() {
        StringBuilder sb = new StringBuilder();
        sb.append("Available Test Accounts:\n");
        for (String accountId : accounts.keySet()) {
            sb.append("• ").append(accountId).append("\n");
        }
        return sb.toString();
    }
}
