package service;

import java.math.BigDecimal;
import java.util.List;

import dataStore.DataStore;
import transaction.TransactionManager;

/**
 * Transactional Proxy for User Service
 * Wraps User_service methods with transaction management and rollback capability
 */
public class User_serviceProxy {
    
    private User_service userService;
    private TransactionManager transactionManager;
    
    public User_serviceProxy(User_service userService, TransactionManager transactionManager) {
        this.userService = userService;
        this.transactionManager = transactionManager;
    }
    
    /**
     * Cash in operation with transaction support
     * Automatically rolls back if operation fails
     * 
     * @param amount the amount to add to balance
     * @return operation result message
     */
    public String cashInWithTransaction(BigDecimal amount) {
        try {
            return transactionManager.executeInTransaction(() -> {
                // Validate input before transaction
                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Amount must be positive");
                }
                return userService.cashIn(amount);
            });
        } catch (Exception e) {
            System.err.println("Cash in transaction failed: " + e.getMessage());
            return "Cash in failed: " + e.getMessage();
        }
    }
    
    /**
     * Direct access to underlying service (without transaction)
     */
    public User_service getUnderlyingService() {
        return userService;
    }
}
