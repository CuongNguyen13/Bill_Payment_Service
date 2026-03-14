package transaction;

/**
 * Enumeration for transaction status
 */
public enum TransactionStatus {
    PENDING("Pending"),
    COMMITTED("Committed"),
    ROLLED_BACK("Rolled Back"),
    FAILED("Failed");
    
    private final String description;
    
    TransactionStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
