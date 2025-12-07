import java.io.*;
import java.net.*;
import java.util.*;

public class BankServer {
    private static final int PORT = 8080;
    private static Map<String, Account> accounts = new HashMap<>();
    private static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        accounts.put("Linah", new Account("Linah", "pass123", 6000));
        accounts.put("Yasmina", new Account("Yasmina", "pass123", 5000));
        accounts.put("Ahmed", new Account("Ahmed", "pass123", 4000));

        System.out.println("Bank Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized Account authenticate(String username, String password) {
        Account account = accounts.get(username);
        if (account != null && account.getPassword().equals(password)) {
            return account;
        }
        return null;
    }

    public static synchronized Account getAccount(String username) {
        return accounts.get(username);
    }

    public static synchronized void addClient(ClientHandler client) {
        clients.add(client);
    }

    public static synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    public static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
}
