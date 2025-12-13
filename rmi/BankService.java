package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RMI Interface for Banking Operations
 * Handles all banking operations for clients
 */
public interface BankService extends Remote {

    /**
     * Authenticate a client with username and password
     * 
     * @param username The username
     * @param password The password
     * @return true if authentication is successful, false otherwise
     * @throws RemoteException
     */
    boolean authenticate(String username, String password) throws RemoteException;

    /**
     * Create a new account
     * 
     * @param username       The username
     * @param password       The password
     * @param initialBalance The initial balance
     * @return true if account creation is successful, false otherwise
     * @throws RemoteException
     */
    boolean createAccount(String username, String password, double initialBalance) throws RemoteException;

    /**
     * Get the current balance of an account
     * 
     * @param username The username
     * @return The current balance
     * @throws RemoteException
     */
    double getBalance(String username) throws RemoteException;

    /**
     * Deposit money into an account
     * 
     * @param username The username
     * @param amount   The amount to deposit
     * @return The new balance after deposit
     * @throws RemoteException
     */
    double deposit(String username, double amount) throws RemoteException;

    /**
     * Withdraw money from an account
     * 
     * @param username The username
     * @param amount   The amount to withdraw
     * @return The new balance after withdrawal, or -1 if insufficient funds
     * @throws RemoteException
     */
    double withdraw(String username, double amount) throws RemoteException;

    /**
     * Transfer money from one account to another
     * 
     * @param fromUsername The sender's username
     * @param toUsername   The recipient's username
     * @param amount       The amount to transfer
     * @return true if transfer is successful, false otherwise
     * @throws RemoteException
     */
    boolean transfer(String fromUsername, String toUsername, double amount) throws RemoteException;
}
