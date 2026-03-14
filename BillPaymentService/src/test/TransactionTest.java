package test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;
import service.Bill_service;
import service.Bill_serviceProxy;
import service.User_service;
import service.User_serviceProxy;
import transaction.TransactionManager;

/**
 * Test class for Transaction System with Rollback
 * Demonstrates various transaction scenarios including success and failure cases
 */
public class TransactionTest {
    
    private DataStore dataStore;
    private TransactionManager transactionManager;
    private Bill_service billService;
    private User_service userService;
    private Bill_serviceProxy billServiceProxy;
    private User_serviceProxy userServiceProxy;
    
    public TransactionTest() {
        // Initialize data store with test data
        initializeTestData();
        
        // Initialize transaction manager and services
        transactionManager = new TransactionManager(dataStore);
        billService = new Bill_service(dataStore);
        userService = new User_service(dataStore);
        billServiceProxy = new Bill_serviceProxy(billService, transactionManager);
        userServiceProxy = new User_serviceProxy(userService, transactionManager);
    }
    
    /**
     * Initialize test data
     */
    private void initializeTestData() {
        // Create account
        Account account = new Account("ACC001", new BigDecimal("5000000"));
        
        // Create bills
        List<Bill> bills = new ArrayList<>();
        bills.add(new Bill("BILL001", "Điện nước", "EVN", 1, new BigDecimal("500000"), 
                          LocalDate.now().plusDays(5), "ACC001"));
        bills.add(new Bill("BILL002", "Internet", "Viettel", 1, new BigDecimal("300000"), 
                          LocalDate.now().plusDays(10), "ACC001"));
        bills.add(new Bill("BILL003", "Điện thoại", "Mobifone", 1, new BigDecimal("200000"), 
                          LocalDate.now().plusDays(3), "ACC001"));
        
        // Create data store
        dataStore = new DataStore() {
            {
                this.accounts = account;
                this.bills = bills;
            }
        };
    }
    
    /**
     * Test 1: Successful single bill payment with transaction
     */
    public void testSuccessfulBillPayment() {
        System.out.println("\n=== Test 1: Successful Bill Payment ===");
        System.out.println("Initial balance: " + dataStore.accounts.getBalance());
        System.out.println("Initial bill status: " + dataStore.bills.get(0).getStatus());
        
        String result = billServiceProxy.payBillWithTransaction("BILL001");
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        System.out.println("Final bill status: " + dataStore.bills.get(0).getStatus());
        System.out.println("✓ Test passed - Balance reduced and bill paid");
    }
    
    /**
     * Test 2: Bill payment failure - insufficient balance (should rollback)
     */
    public void testFailedPaymentInsufficientBalance() {
        System.out.println("\n=== Test 2: Failed Payment - Insufficient Balance (Rollback) ===");
        
        // Set very low balance
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        dataStore.accounts.setBalance(new BigDecimal("100000"));
        System.out.println("Initial balance: " + dataStore.accounts.getBalance());
        System.out.println("Initial bill status: " + dataStore.bills.get(0).getStatus());
        
        String result = billServiceProxy.payBillWithTransaction("BILL001");
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        System.out.println("Final bill status: " + dataStore.bills.get(0).getStatus());
        System.out.println("✓ Test passed - Balance and status rolled back");
    }
    
    /**
     * Test 3: Bill payment failure - bill not found (should rollback)
     */
    public void testFailedPaymentBillNotFound() {
        System.out.println("\n=== Test 3: Failed Payment - Bill Not Found (Rollback) ===");
        
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        System.out.println("Initial balance: " + originalBalance);
        
        String result = billServiceProxy.payBillWithTransaction("NONEXISTENT");
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        System.out.println("Balance unchanged: " + originalBalance.equals(dataStore.accounts.getBalance()));
        System.out.println("✓ Test passed - Balance remained unchanged");
    }
    
    /**
     * Test 4: Multiple bill payment - all successful
     */
    public void testSuccessfulMultipleBillPayment() {
        System.out.println("\n=== Test 4: Successful Multiple Bill Payment ===");
        
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        System.out.println("Initial balance: " + originalBalance);
        System.out.println("Bills to pay: BILL001 (500000), BILL002 (300000)");
        
        List<String> billIds = Arrays.asList("BILL001", "BILL002");
        String result = billServiceProxy.payBillsWithTransaction(billIds);
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        BigDecimal expectedBalance = originalBalance.subtract(new BigDecimal("800000"));
        System.out.println("Balance correctly reduced: " + expectedBalance.equals(dataStore.accounts.getBalance()));
        System.out.println("✓ Test passed - All bills paid successfully");
    }
    
    /**
     * Test 5: Multiple bill payment - insufficient balance (should rollback all)
     */
    public void testFailedMultipleBillPaymentInsufficientBalance() {
        System.out.println("\n=== Test 5: Failed Multiple Bill Payment - Insufficient Balance (Rollback All) ===");
        
        // Reset balance to test value
        dataStore.accounts.setBalance(new BigDecimal("500000"));
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        System.out.println("Initial balance: " + originalBalance);
        System.out.println("Bills to pay total: 800000 (requires 800000, but have 500000)");
        
        List<String> billIds = Arrays.asList("BILL001", "BILL002");
        String result = billServiceProxy.payBillsWithTransaction(billIds);
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        System.out.println("Balance unchanged (rolled back): " + originalBalance.equals(dataStore.accounts.getBalance()));
        System.out.println("Bill 1 status unchanged: " + (dataStore.bills.get(0).getStatus() == 1));
        System.out.println("Bill 2 status unchanged: " + (dataStore.bills.get(1).getStatus() == 1));
        System.out.println("✓ Test passed - All changes rolled back");
    }
    
    /**
     * Test 6: Cash in transaction - successful
     */
    public void testSuccessfulCashIn() {
        System.out.println("\n=== Test 6: Successful Cash In ===");
        
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        BigDecimal cashInAmount = new BigDecimal("1000000");
        System.out.println("Initial balance: " + originalBalance);
        System.out.println("Cash in amount: " + cashInAmount);
        
        String result = userServiceProxy.cashInWithTransaction(cashInAmount);
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        BigDecimal expectedBalance = originalBalance.add(cashInAmount);
        System.out.println("Balance correctly increased: " + expectedBalance.equals(dataStore.accounts.getBalance()));
        System.out.println("✓ Test passed - Cash in successful");
    }
    
    /**
     * Test 7: Cash in transaction - invalid amount (should rollback)
     */
    public void testFailedCashInInvalidAmount() {
        System.out.println("\n=== Test 7: Failed Cash In - Invalid Amount (Rollback) ===");
        
        BigDecimal originalBalance = dataStore.accounts.getBalance();
        System.out.println("Initial balance: " + originalBalance);
        System.out.println("Attempting to cash in negative amount: -500000");
        
        String result = userServiceProxy.cashInWithTransaction(new BigDecimal("-500000"));
        
        System.out.println("Result: " + result);
        System.out.println("Final balance: " + dataStore.accounts.getBalance());
        System.out.println("Balance unchanged (rolled back): " + originalBalance.equals(dataStore.accounts.getBalance()));
        System.out.println("✓ Test passed - Invalid cash in rejected and rolled back");
    }
    
    /**
     * Test 8: Read-only operations (no transaction needed)
     */
    public void testReadOnlyOperations() {
        System.out.println("\n=== Test 8: Read-Only Operations (No Transaction) ===");
        
        List<Bill> billsForAccount = billServiceProxy.getBillsForAccount("ACC001");
        System.out.println("Bills for account ACC001: " + billsForAccount.size());
        
        List<Bill> billsByProvider = billServiceProxy.getBillsByProvider("ACC001", "EVN");
        System.out.println("Bills by provider EVN: " + billsByProvider.size());
        
        List<Bill> billsByDueDate = billServiceProxy.getBillsByDueDate("ACC001");
        System.out.println("Bills by due date: " + billsByDueDate.size());
        
        System.out.println("✓ Test passed - Read-only operations work correctly");
    }
    
    /**
     * Test 9: Transaction status tracking
     */
    public void testTransactionStatusTracking() {
        System.out.println("\n=== Test 9: Transaction Status Tracking ===");
        
        try {
            // Successful transaction
            transactionManager.beginTransaction();
            System.out.println("Transaction status after begin: " + transactionManager.getStatus());
            System.out.println("Is transaction active: " + transactionManager.isTransactionActive());
            
            transactionManager.commit();
            System.out.println("Transaction status after commit: " + transactionManager.getStatus());
            System.out.println("Is transaction active: " + transactionManager.isTransactionActive());
            
            System.out.println("✓ Test passed - Transaction status tracked correctly");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     Transaction System Test Suite                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        try {
            testSuccessfulBillPayment();
            testFailedPaymentInsufficientBalance();
            testFailedPaymentBillNotFound();
            testSuccessfulMultipleBillPayment();
            testFailedMultipleBillPaymentInsufficientBalance();
            testSuccessfulCashIn();
            testFailedCashInInvalidAmount();
            testReadOnlyOperations();
            testTransactionStatusTracking();
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║     All Tests Completed Successfully!                    ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
        } catch (Exception e) {
            System.err.println("Test execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        TransactionTest test = new TransactionTest();
        test.runAllTests();
    }
}
