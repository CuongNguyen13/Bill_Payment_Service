package transaction;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of Transaction interface
 * Manages transaction lifecycle with snapshot-based rollback
 */
public class TransactionImpl implements Transaction {
    
    private DataStore dataStore;
    private Snapshot snapshot;
    private TransactionStatus status;
    private boolean isActive;
    
    public TransactionImpl(DataStore dataStore) {
        this.dataStore = dataStore;
        this.snapshot = new Snapshot();
        this.status = TransactionStatus.PENDING;
        this.isActive = false;
    }
    
    @Override
    public void begin() {
        if (isActive) {
            throw new IllegalStateException("Transaction is already active");
        }
        
        // Create snapshot of current state
        snapshot = new Snapshot();
        
        // Snapshot account
        if (dataStore.accounts != null) {
            snapshot.saveAccountSnapshot(dataStore.accounts.getId(), 
                                        dataStore.accounts.getBalance());
        }
        
        // Snapshot all bills
        if (dataStore.bills != null) {
            for (Bill bill : dataStore.bills) {
                Snapshot.BillSnapshot billSnapshot = new Snapshot.BillSnapshot(
                    bill.getId(),
                    bill.getName(),
                    bill.getProvider(),
                    bill.getStatus(),
                    bill.getAmount(),
                    bill.getDueDate().toString(),
                    bill.getAccountId()
                );
                snapshot.saveBillSnapshot(bill.getId(), billSnapshot);
            }
        }
        
        isActive = true;
        status = TransactionStatus.PENDING;
    }
    
    @Override
    public void commit() throws Exception {
        if (!isActive) {
            throw new IllegalStateException("No active transaction to commit");
        }
        
        try {
            // Save changes to CSV
            dataStore.saveToCSV();
            status = TransactionStatus.COMMITTED;
            isActive = false;
        } catch (Exception e) {
            status = TransactionStatus.FAILED;
            isActive = false;
            throw new Exception("Transaction commit failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void rollback() {
        if (!isActive && status != TransactionStatus.FAILED) {
            throw new IllegalStateException("No active transaction to rollback");
        }
        
        try {
            // Restore account state
            if (snapshot != null && dataStore.accounts != null) {
                dataStore.accounts.setBalance(snapshot.getAccountBalance());
            }
            
            // Restore all bills state
            if (snapshot != null && dataStore.bills != null) {
                for (Bill bill : new ArrayList<>(dataStore.bills)) {
                    if (snapshot.hasBillSnapshot(bill.getId())) {
                        Snapshot.BillSnapshot billSnapshot = snapshot.getBillSnapshot(bill.getId());
                        bill.setName(billSnapshot.getName());
                        bill.setProvider(billSnapshot.getProvider());
                        bill.setStatus(billSnapshot.getStatus());
                        bill.setAmount(billSnapshot.getAmount());
                        bill.setDueDate(LocalDate.parse(billSnapshot.getDueDate()));
                        bill.setAccountId(billSnapshot.getAccountId());
                    }
                }
            }
            
            status = TransactionStatus.ROLLED_BACK;
            isActive = false;
        } catch (Exception e) {
            System.err.println("Error during rollback: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public boolean isActive() {
        return isActive;
    }
    
    @Override
    public TransactionStatus getStatus() {
        return status;
    }
}
