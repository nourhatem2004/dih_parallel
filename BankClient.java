import java.io.*;
import java.net.*;
import java.util.Scanner;

public class BankClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 8080;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Scanner scanner;

    public BankClient() {
        scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Login
            System.out.print(in.readLine());
            String username = scanner.nextLine();
            out.println(username);

            System.out.print(in.readLine());
            String password = scanner.nextLine();
            out.println(password);

            String loginResponse = in.readLine();
            
            new Thread(new ServerListener()).start();
            if (loginResponse.equals("LOGIN_FAILED")) {
                System.out.println("Login failed. Invalid credentials.");
                socket.close();
                return;
            }

            System.out.println("Login successful. " + in.readLine());

            // Main menu loop
            while (true) {
                System.out.println("\n--- Banking Menu ---");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Transfer");
                System.out.println("5. Transaction History");
                System.out.println("6. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        out.println("BALANCE");
                        break;

                    case "2":
                        System.out.print("Enter deposit amount: $");
                        String depositAmount = scanner.nextLine();
                        out.println("DEPOSIT|" + depositAmount);
                        break;

                    case "3":
                        System.out.print("Enter withdrawal amount: $");
                        String withdrawAmount = scanner.nextLine();
                        out.println("WITHDRAW|" + withdrawAmount);
                        break;

                    case "4":
                        System.out.print("Enter recipient username: ");
                        String recipient = scanner.nextLine();
                        System.out.print("Enter transfer amount: $");
                        String transferAmount = scanner.nextLine();
                        out.println("TRANSFER|" + recipient + "|" + transferAmount);
                        break;

                    case "5":
                        out.println("HISTORY");
                        break;

                    case "6":
                        System.out.println("Exiting...");
                        socket.close();
                        return;

                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error connecting to server: " + e.getMessage());
        }
    }

    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.startsWith("UPDATE|")) {
                        String[] parts = message.split("\\|");
                        System.out.println("\n[Server Update] " + parts[1] + " balance updated to: $" + parts[2]);
                        System.out.print("Choose an option: ");
                    } else {
                        System.out.println(message);
                    }
                }
            } catch (IOException e) {
            }
        }
    }

    public static void main(String[] args) {
        BankClient client = new BankClient();
        client.start();
    }
}
