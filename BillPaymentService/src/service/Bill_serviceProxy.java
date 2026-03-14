package service;

import java.math.BigDecimal;
import java.util.List;

import dataStore.DataStore;
import entity.Bill;
import transaction.TransactionManager;

/**
 * Transactional Proxy for Bill Service
 * Wraps Bill_service methods with transaction management and rollback capability
 */
public class Bill_serviceProxy {
    
    private Bill_service billService;
    private TransactionManager transactionManager;
    
    public Bill_serviceProxy(Bill_service billService, TransactionManager transactionManager) {
        this.billService = billService;
        this.transactionManager = transactionManager;
    }
    
    /**
     * Pay single bill with transaction support
     * Automatically rolls back if payment fails
     * 
     * @param billId the ID of bill to pay
     * @return operation result message
     */
    public String payBillWithTransaction(String billId) {
        try {
            return transactionManager.executeInTransaction(() -> {
                // Validate input
                if (billId == null || billId.trim().isEmpty()) {
                    throw new IllegalArgumentException("Bill ID cannot be empty");
                }
                
                String result = billService.payBill(billId);
                
                // Check if payment was successful
                if (result.contains("Not found") || result.contains("Not enough")) {
                    throw new Exception(result);
                }
                
                return result;
            });
        } catch (Exception e) {
            System.err.println("Payment transaction failed: " + e.getMessage());
            return "Payment failed: " + e.getMessage();
        }
    }
    
    /**
     * Pay multiple bills with transaction support
     * All bills must be paid successfully or all changes are rolled back
     * 
     * @param billIds list of bill IDs to pay
     * @return operation result message
     */
    public String payBillsWithTransaction(List<String> billIds) {
        try {
            return transactionManager.executeInTransaction(() -> {
                // Validate input
                if (billIds == null || billIds.isEmpty()) {
                    throw new IllegalArgumentException("Bill IDs list cannot be empty");
                }
                
                String result = billService.payBills(billIds);
                
                // Check if payment was successful
                if (result.contains("Not found") || result.contains("Not enough")) {
                    throw new Exception(result);
                }
                
                return result;
            });
        } catch (Exception e) {
            System.err.println("Batch payment transaction failed: " + e.getMessage());
            return "Batch payment failed: " + e.getMessage();
        }
    }
    
    /**
     * Get bills for account (read-only, no transaction needed)
     */
    public List<Bill> getBillsForAccount(String accountId) {
        return billService.getBillsForAccount(accountId);
    }
    
    /**
     * Get bills by provider (read-only, no transaction needed)
     */
    public List<Bill> getBillsByProvider(String accountId, String provider) {
        return billService.getBillsByProvider(accountId, provider);
    }
    
    /**
     * Get bills by status (read-only, no transaction needed)
     */
    public List<String> getBillsByStatus(String accountId) {
        return billService.getBillsByStatus(accountId);
    }
    
    /**
     * Get bills by due date (read-only, no transaction needed)
     */
    public List<Bill> getBillsByDueDate(String accountId) {
        return billService.getBillsByDueDate(accountId);
    }
    
    /**
     * Get overdue bills (read-only, no transaction needed)
     */
    public List<Bill> getOverdueBills(String accountId) {
        return billService.getOverdueBills(accountId);
    }
    
    /**
     * Direct access to underlying service (without transaction)
     */
    public Bill_service getUnderlyingService() {
        return billService;
    }
}
