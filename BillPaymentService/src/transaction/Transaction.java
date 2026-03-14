package transaction;

/**
 * Interface for transaction management
 * Defines contract for transaction operations with rollback capability
 */
public interface Transaction {
    
    /**
     * Begin a new transaction
     */
    void begin();
    
    /**
     * Commit the transaction
     */
    void commit() throws Exception;
    
    /**
     * Rollback the transaction to the previous state
     */
    void rollback();
    
    /**
     * Check if transaction is active
     */
    boolean isActive();
    
    /**
     * Get transaction status
     */
    TransactionStatus getStatus();
}
