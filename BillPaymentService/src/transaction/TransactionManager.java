package transaction;

import dataStore.DataStore;

/**
 * Transaction Manager
 * Manages transaction lifecycle for the application
 * Provides thread-local transaction management
 */
public class TransactionManager {
    
    private static final ThreadLocal<Transaction> currentTransaction = new ThreadLocal<>();
    private DataStore dataStore;
    
    public TransactionManager(DataStore dataStore) {
        this.dataStore = dataStore;
    }
    
    /**
     * Begin a new transaction
     */
    public synchronized void beginTransaction() {
        if (currentTransaction.get() != null && currentTransaction.get().isActive()) {
            throw new IllegalStateException("Transaction already in progress");
        }
        
        Transaction transaction = new TransactionImpl(dataStore);
        transaction.begin();
        currentTransaction.set(transaction);
    }
    
    /**
     * Commit the current transaction
     */
    public synchronized void commit() throws Exception {
        Transaction transaction = currentTransaction.get();
        if (transaction == null || !transaction.isActive()) {
            throw new IllegalStateException("No active transaction to commit");
        }
        
        try {
            transaction.commit();
        } finally {
            currentTransaction.remove();
        }
    }
    
    /**
     * Rollback the current transaction
     */
    public synchronized void rollback() {
        Transaction transaction = currentTransaction.get();
        if (transaction != null) {
            transaction.rollback();
            currentTransaction.remove();
        }
    }
    
    /**
     * Get current transaction status
     */
    public TransactionStatus getStatus() {
        Transaction transaction = currentTransaction.get();
        return transaction != null ? transaction.getStatus() : null;
    }
    
    /**
     * Check if transaction is active
     */
    public boolean isTransactionActive() {
        Transaction transaction = currentTransaction.get();
        return transaction != null && transaction.isActive();
    }
    
    /**
     * Execute operation within a transaction with automatic rollback on exception
     */
    public <T> T executeInTransaction(TransactionCallback<T> callback) throws Exception {
        beginTransaction();
        try {
            T result = callback.doInTransaction();
            commit();
            return result;
        } catch (Exception e) {
            rollback();
            throw e;
        }
    }
    
    /**
     * Execute operation within a transaction (void return)
     */
    public void executeInTransaction(VoidTransactionCallback callback) throws Exception {
        beginTransaction();
        try {
            callback.doInTransaction();
            commit();
        } catch (Exception e) {
            rollback();
            throw e;
        }
    }
    
    /**
     * Callback interface for operations returning a value
     */
    @FunctionalInterface
    public interface TransactionCallback<T> {
        T doInTransaction() throws Exception;
    }
    
    /**
     * Callback interface for void operations
     */
    @FunctionalInterface
    public interface VoidTransactionCallback {
        void doInTransaction() throws Exception;
    }
}
