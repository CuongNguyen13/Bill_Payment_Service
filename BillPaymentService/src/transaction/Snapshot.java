package transaction;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

/**
 * Snapshot class to backup the state of data before transaction
 * Stores copies of accounts and bills for rollback purposes
 */
public class Snapshot implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // Backup data for Account
    private String accountId;
    private BigDecimal accountBalance;
    
    // Backup data for Bills
    private Map<String, BillSnapshot> billSnapshots;
    
    public Snapshot() {
        this.billSnapshots = new HashMap<>();
    }
    
    // Account snapshot methods
    public void saveAccountSnapshot(String id, BigDecimal balance) {
        this.accountId = id;
        this.accountBalance = new BigDecimal(balance.toString()); // Create copy
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public BigDecimal getAccountBalance() {
        return accountBalance;
    }
    
    // Bill snapshot methods
    public void saveBillSnapshot(String billId, BillSnapshot billSnapshot) {
        this.billSnapshots.put(billId, billSnapshot.copy());
    }
    
    public BillSnapshot getBillSnapshot(String billId) {
        return billSnapshots.get(billId);
    }
    
    public Map<String, BillSnapshot> getBillSnapshots() {
        return new HashMap<>(billSnapshots);
    }
    
    public boolean hasBillSnapshot(String billId) {
        return billSnapshots.containsKey(billId);
    }
    
    /**
     * Inner class to represent bill snapshot
     */
    public static class BillSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String id;
        private String name;
        private String provider;
        private int status;
        private BigDecimal amount;
        private String dueDate;
        private String accountId;
        
        public BillSnapshot() {}
        
        public BillSnapshot(String id, String name, String provider, int status, 
                           BigDecimal amount, String dueDate, String accountId) {
            this.id = id;
            this.name = name;
            this.provider = provider;
            this.status = status;
            this.amount = new BigDecimal(amount.toString());
            this.dueDate = dueDate;
            this.accountId = accountId;
        }
        
        // Getters and Setters
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getProvider() {
            return provider;
        }
        
        public void setProvider(String provider) {
            this.provider = provider;
        }
        
        public int getStatus() {
            return status;
        }
        
        public void setStatus(int status) {
            this.status = status;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public String getDueDate() {
            return dueDate;
        }
        
        public void setDueDate(String dueDate) {
            this.dueDate = dueDate;
        }
        
        public String getAccountId() {
            return accountId;
        }
        
        public void setAccountId(String accountId) {
            this.accountId = accountId;
        }
        
        public BillSnapshot copy() {
            return new BillSnapshot(this.id, this.name, this.provider, this.status,
                                   this.amount, this.dueDate, this.accountId);
        }
    }
}
