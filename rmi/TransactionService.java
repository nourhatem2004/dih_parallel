package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * RMI Interface for Transaction History and Account Updates
 * Provides access to transaction history and account updates
 */
public interface TransactionService extends Remote {

    /**
     * Get the transaction history for an account
     * 
     * @param username The username
     * @return A list of transaction descriptions
     * @throws RemoteException
     */
    List<String> getTransactionHistory(String username) throws RemoteException;

    /**
     * Get account information
     * 
     * @param username The username
     * @return Account information as a string
     * @throws RemoteException
     */
    String getAccountInfo(String username) throws RemoteException;

    /**
     * Add a transaction to the history
     * 
     * @param username    The username
     * @param transaction The transaction description
     * @throws RemoteException
     */
    void addTransaction(String username, String transaction) throws RemoteException;
}
