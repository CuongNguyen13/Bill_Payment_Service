package test;

import service.*;
import transaction.*;
import dataStore.DataStore;
import entity.Account;
import java.math.BigDecimal;

/**
 * SoftLockDemonstrator - Demonstrates the soft lock mechanism and request queue system
 * Shows how balance locks are acquired during transactions and how requests are queued when locked
 */
public class SoftLockDemonstrator {
    
    public static void main(String[] args) throws Exception {
        System.out.println("╔" + "═".repeat(78) + "╗");
        System.out.println("║" + " ".repeat(20) + "SOFT LOCK AND REQUEST QUEUE DEMO" + " ".repeat(26) + "║");
        System.out.println("╚" + "═".repeat(78) + "╝\n");
        
        // Setup: Create a test data store with a sample account
        DataStore dataStore = new DataStore();
        Account account = new Account("ACC001", new BigDecimal("1000.00"));
        dataStore.accounts = account;
        
        System.out.println("Initial Account State:");
        System.out.println("  Account ID: " + account.getId());
        System.out.println("  Balance: " + account.getBalance());
        System.out.println();
        
        // Demo 1: Soft lock acquisition during transaction
        demonstrateTransactionLocking(dataStore);
        
        // Demo 2: Request queueing when balance is locked
        demonstrateRequestQueueing(dataStore);
        
        // Demo 3: Monitor lock and queue status
        demonstrateMonitoring(account.getId());
    }
    
    /**
     * Demo 1: Show how soft locks are acquired during transactions
     */
    private static void demonstrateTransactionLocking(DataStore dataStore) throws Exception {
        System.out.println("─".repeat(80));
        System.out.println("DEMO 1: TRANSACTION SOFT LOCK ACQUISITION");
        System.out.println("─".repeat(80) + "\n");
        
        TransactionManager txManager = new TransactionManager(dataStore);
        String accountId = dataStore.accounts.getId();
        
        System.out.println("Before Transaction:");
        System.out.println("  " + BalanceLockManager.getLockInfo(accountId));
        System.out.println();
        
        // Begin transaction - this acquires the soft lock
        System.out.println("Starting transaction...");
        txManager.beginTransaction();
        System.out.println("✓ Transaction started\n");
        
        System.out.println("After beginTransaction():");
        System.out.println("  " + BalanceLockManager.getLockInfo(accountId));
        System.out.println();
        
        // Modify balance within transaction
        System.out.println("Modifying balance within transaction...");
        dataStore.accounts.addBalance(new BigDecimal("100.00"));
        System.out.println("✓ Added 100.00 to balance");
        System.out.println("  New balance: " + dataStore.accounts.getBalance());
        System.out.println("  Lock still active: " + BalanceLockManager.isBalanceLocked(accountId));
        System.out.println();
        
        // Commit transaction - this releases the soft lock
        System.out.println("Committing transaction...");
        txManager.commit();
        System.out.println("✓ Transaction committed\n");
        
        System.out.println("After Commit:");
        System.out.println("  " + BalanceLockManager.getLockInfo(accountId));
        System.out.println("  Final Balance: " + dataStore.accounts.getBalance());
        System.out.println();
    }
    
    /**
     * Demo 2: Show how requests are queued when balance is locked
     */
    private static void demonstrateRequestQueueing(DataStore dataStore) throws Exception {
        System.out.println("─".repeat(80));
        System.out.println("DEMO 2: REQUEST QUEUEING WHEN BALANCE IS LOCKED");
        System.out.println("─".repeat(80) + "\n");
        
        String accountId = dataStore.accounts.getId();
        TransactionManager txManager = new TransactionManager(dataStore);
        User_service userService = new User_service(dataStore);
        
        System.out.println("Step 1: Manually lock the balance (simulate ongoing transaction)");
        BalanceLockManager.acquireLock(accountId, "DEMO-TXN-001");
        System.out.println("✓ Balance locked");
        System.out.println("  " + BalanceLockManager.getLockInfo(accountId));
        System.out.println("  Queue size: " + RequestQueue.getQueueSize(accountId));
        System.out.println();
        
        System.out.println("Step 2: Try to perform cashIn operation (will be queued)");
        String result = userService.cashIn(new BigDecimal("50.00"));
        System.out.println("Response: " + result);
        System.out.println("  Queue size: " + RequestQueue.getQueueSize(accountId));
        System.out.println();
        
        System.out.println("Step 3: Check queued requests");
        System.out.println(RequestQueue.getQueueStats(accountId));
        
        System.out.println("Step 4: Release the lock");
        BalanceLockManager.releaseLock(accountId, "DEMO-TXN-001");
        System.out.println("✓ Balance lock released");
        System.out.println("  " + BalanceLockManager.getLockInfo(accountId));
        System.out.println("  Queue size: " + RequestQueue.getQueueSize(accountId));
        System.out.println();
    }
    
    /**
     * Demo 3: Monitor lock and queue status
     */
    private static void demonstrateMonitoring(String accountId) throws Exception {
        System.out.println("─".repeat(80));
        System.out.println("DEMO 3: STATUS MONITORING");
        System.out.println("─".repeat(80) + "\n");
        
        System.out.println("Using LockManagementUtil for comprehensive monitoring:\n");
        
        // Display account status
        LockManagementUtil.displayAccountStatus(accountId);
        
        System.out.println("Admin Functions Available:");
        System.out.println("  • LockManagementUtil.displayAccountStatus(accountId)");
        System.out.println("  • LockManagementUtil.getDetailedQueueInfo(accountId)");
        System.out.println("  • LockManagementUtil.getQueuedRequests(accountId)");
        System.out.println("  • LockManagementUtil.getRequestDetails(requestId)");
        System.out.println("  • LockManagementUtil.cancelRequest(requestId)");
        System.out.println("  • LockManagementUtil.releaseLockedBalance(accountId)");
        System.out.println("  • LockManagementUtil.clearAllQueues(accountId)\n");
    }
}
