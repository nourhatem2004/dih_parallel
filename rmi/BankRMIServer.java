package rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI Bank Server
 * Starts the RMI registry and binds the banking services
 */
public class BankRMIServer {

    private static final int RMI_PORT = 1099;
    private static final String BANK_SERVICE_NAME = "BankService";
    private static final String TRANSACTION_SERVICE_NAME = "TransactionService";

    public static void main(String[] args) {
        try {
            // Create and export the RMI registry on the specified port
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("RMI Registry created on port " + RMI_PORT);

            // Create the service implementation
            BankServiceImpl bankService = new BankServiceImpl();

            // Bind both services to the registry
            registry.rebind(BANK_SERVICE_NAME, bankService);
            registry.rebind(TRANSACTION_SERVICE_NAME, bankService);

            System.out.println("Bank RMI Server is running...");
            System.out.println("Services registered:");
            System.out.println("  - " + BANK_SERVICE_NAME);
            System.out.println("  - " + TRANSACTION_SERVICE_NAME);
            System.out.println("\nDefault accounts:");
            System.out.println("  - Linah (password: pass123, balance: $6000)");
            System.out.println("  - Yasmina (password: pass123, balance: $5000)");
            System.out.println("  - Ahmed (password: pass123, balance: $4000)");
            System.out.println("\nServer ready to accept client requests...");

            // Keep the server running
            Thread.currentThread().join();

        } catch (RemoteException e) {
            System.err.println("RMI Server exception: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("Server interrupted: " + e.getMessage());
        }
    }
}
