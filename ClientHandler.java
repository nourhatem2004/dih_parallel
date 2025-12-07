import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Account account;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("Enter username:");
            String username = in.readLine();
            out.println("Enter password:");
            String password = in.readLine();

            account = BankServer.authenticate(username, password);
            if (account == null) {
                out.println("LOGIN_FAILED");
                socket.close();
                return;
            }

            out.println("LOGIN_SUCCESS");
            out.println("Current Balance: $" + account.getBalance());
            System.out.println("Client " + username + " logged in successfully.");

            BankServer.addClient(this);

            String request;
            while ((request = in.readLine()) != null) {
                processRequest(request);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + (account != null ? account.getUsername() : "Unknown"));
        } finally {
            BankServer.removeClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processRequest(String request) {
        String[] parts = request.split("\\|");
        String command = parts[0];

        try {
            switch (command) {
                case "BALANCE":
                    out.println("Current Balance: $" + account.getBalance());
                    break;

                case "DEPOSIT":
                    double depositAmount = Double.parseDouble(parts[1]);
                    account.deposit(depositAmount);
                    out.println("Deposit successful. New Balance: $" + account.getBalance());
                    System.out.println("Deposit: $" + depositAmount + ". New Balance: $" + account.getBalance());
                    BankServer.broadcast("UPDATE|" + account.getUsername() + "|" + account.getBalance());
                    break;

                case "WITHDRAW":
                    double withdrawAmount = Double.parseDouble(parts[1]);
                    if (account.withdraw(withdrawAmount)) {
                        out.println("Withdrawal successful. New Balance: $" + account.getBalance());
                        System.out.println("Withdrawal: $" + withdrawAmount + ". New Balance: $" + account.getBalance());
                        BankServer.broadcast("UPDATE|" + account.getUsername() + "|" + account.getBalance());
                    } else {
                        out.println("Withdrawal failed. Insufficient funds.");
                    }
                    break;

                case "TRANSFER":
                    String toUsername = parts[1];
                    double transferAmount = Double.parseDouble(parts[2]);
                    Account toAccount = BankServer.getAccount(toUsername);

                    if (toAccount == null) {
                        out.println("Transfer failed. Recipient not found.");
                    } else if (account.withdraw(transferAmount)) {
                        toAccount.deposit(transferAmount);
                        String transferMsg = "Transfer: $" + transferAmount + " to " + toUsername + 
                                           ". " + account.getUsername() + " Balance: $" + account.getBalance() + 
                                           ", " + toUsername + " Balance: $" + toAccount.getBalance();
                        out.println("Transfer successful. New Balance: $" + account.getBalance());
                        System.out.println(transferMsg);
                        BankServer.broadcast("UPDATE|" + account.getUsername() + "|" + account.getBalance());
                        BankServer.broadcast("UPDATE|" + toUsername + "|" + toAccount.getBalance());
                    } else {
                        out.println("Transfer failed. Insufficient funds.");
                    }
                    break;

                case "HISTORY":
                    out.println("Transaction History:\n" + account.getTransactionHistory());
                    break;

                default:
                    out.println("Unknown command.");
            }
        } catch (Exception e) {
            out.println("Error processing request: " + e.getMessage());
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
}
