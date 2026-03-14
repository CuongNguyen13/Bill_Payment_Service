package test;

import java.math.BigDecimal;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;
import service.User_service;
import test.CoreTestFramework;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit Tests for User_service - Using Java Core (No JUnit)
 * Tests cash in operations and account balance management
 */
public class User_serviceTestCore {
    
    private DataStore dataStore;
    private User_service userService;
    
    /**
     * Setup test data before each test
     */
    private void setUp() {
        // Create account with initial balance
        Account account = new Account("ACC001", new BigDecimal("1000000"));
        
        // Create test bills
        List<Bill> bills = new ArrayList<>();
        bills.add(new Bill("BILL001", "Electricity", "EVN", 1, 
                          new BigDecimal("500000"), LocalDate.now().plusDays(5), "ACC001"));
        
        // Create data store
        dataStore = new DataStore() {
            {
                this.accounts = account;
                this.bills = bills;
            }
        };
        
        userService = new User_service(dataStore);
    }
    
    /**
     * Test: Cash in with positive amount
     */
    public void testCashInWithPositiveAmount() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        BigDecimal cashInAmount = new BigDecimal("500000");
        
        String result = userService.cashIn(cashInAmount);
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("available balance"));
        
        // Check balance was increased correctly
        BigDecimal expectedBalance = initialBalance.add(cashInAmount);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Cash in with small amount
     */
    public void testCashInWithSmallAmount() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        BigDecimal cashInAmount = new BigDecimal("0.01");
        
        String result = userService.cashIn(cashInAmount);
        
        CoreTestFramework.assertNotNull(result);
        
        // Check balance was increased
        BigDecimal expectedBalance = initialBalance.add(cashInAmount);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Cash in with large amount
     */
    public void testCashInWithLargeAmount() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        BigDecimal cashInAmount = new BigDecimal("9999999");
        
        String result = userService.cashIn(cashInAmount);
        
        CoreTestFramework.assertNotNull(result);
        
        // Check balance was increased
        BigDecimal expectedBalance = initialBalance.add(cashInAmount);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Cash in with zero amount
     */
    public void testCashInWithZeroAmount() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        BigDecimal cashInAmount = new BigDecimal("0.00");
        
        String result = userService.cashIn(cashInAmount);
        
        CoreTestFramework.assertNotNull(result);
        
        // Check balance remained the same
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Multiple cash ins
     */
    public void testMultipleCashIns() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        // First cash in
        BigDecimal cashIn1 = new BigDecimal("100000");
        userService.cashIn(cashIn1);
        BigDecimal balanceAfterFirst = dataStore.accounts.getBalance();
        
        // Second cash in
        BigDecimal cashIn2 = new BigDecimal("200000");
        userService.cashIn(cashIn2);
        BigDecimal balanceAfterSecond = dataStore.accounts.getBalance();
        
        // Verify both cash ins were applied
        BigDecimal expectedBalanceAfterFirst = initialBalance.add(cashIn1);
        BigDecimal expectedBalanceAfterSecond = expectedBalanceAfterFirst.add(cashIn2);
        
        CoreTestFramework.assertEquals(expectedBalanceAfterFirst, balanceAfterFirst);
        CoreTestFramework.assertEquals(expectedBalanceAfterSecond, balanceAfterSecond);
    }
    
    /**
     * Test: Cash in result message contains current balance
     */
    public void testCashInResultContainsBalance() {
        setUp();
        BigDecimal cashInAmount = new BigDecimal("500000");
        
        String result = userService.cashIn(cashInAmount);
        
        CoreTestFramework.assertNotNull(result);
        // Result should contain the balance information
        CoreTestFramework.assertTrue(result.contains(dataStore.accounts.getBalance().toString()) 
                                     || result.contains("available balance"));
    }
    
    /**
     * Test: Cash in with precision
     */
    public void testCashInWithPrecision() {
        setUp();
        BigDecimal initialBalance = new BigDecimal("1000.50");
        dataStore.accounts.setBalance(initialBalance);
        
        BigDecimal cashInAmount = new BigDecimal("200.75");
        userService.cashIn(cashInAmount);
        
        BigDecimal expectedBalance = new BigDecimal("1201.25");
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Cash in maintains balance integrity
     */
    public void testCashInMaintainsBalanceIntegrity() {
        setUp();
        
        // Do multiple cash ins
        BigDecimal[] amounts = {
            new BigDecimal("100000"),
            new BigDecimal("50000"),
            new BigDecimal("75000")
        };
        
        BigDecimal totalCashIn = new BigDecimal("0");
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        for (BigDecimal amount : amounts) {
            userService.cashIn(amount);
            totalCashIn = totalCashIn.add(amount);
        }
        
        // Final balance should be initial + total cash in
        BigDecimal expectedBalance = initialBalance.add(totalCashIn);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Cash in with negative amount (edge case)
     */
    public void testCashInWithNegativeAmount() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        BigDecimal negativeAmount = new BigDecimal("-500000");
        
        // This should still process (service doesn't validate)
        // Balance will be decreased
        userService.cashIn(negativeAmount);
        
        BigDecimal expectedBalance = initialBalance.add(negativeAmount);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: User service has reference to data store
     */
    public void testUserServiceHasDataStoreReference() {
        setUp();
        CoreTestFramework.assertNotNull(userService);
        // Verify service can access data store methods
        CoreTestFramework.assertNotNull(dataStore.accounts);
    }
    
    /**
     * Test: Cash in returns non-empty result
     */
    public void testCashInReturnsNonEmptyResult() {
        setUp();
        
        String result = userService.cashIn(new BigDecimal("100000"));
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertFalse(result.isEmpty());
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("USER SERVICE TESTS (Core Java)");
        System.out.println("═".repeat(60));
        
        CoreTestFramework.resetCounters();
        
        CoreTestFramework.runTest("Cash In With Positive Amount", 
            () -> testCashInWithPositiveAmount());
        
        CoreTestFramework.runTest("Cash In With Small Amount", 
            () -> testCashInWithSmallAmount());
        
        CoreTestFramework.runTest("Cash In With Large Amount", 
            () -> testCashInWithLargeAmount());
        
        CoreTestFramework.runTest("Cash In With Zero Amount", 
            () -> testCashInWithZeroAmount());
        
        CoreTestFramework.runTest("Multiple Cash Ins", 
            () -> testMultipleCashIns());
        
        CoreTestFramework.runTest("Cash In Result Contains Balance", 
            () -> testCashInResultContainsBalance());
        
        CoreTestFramework.runTest("Cash In With Precision", 
            () -> testCashInWithPrecision());
        
        CoreTestFramework.runTest("Cash In Maintains Balance Integrity", 
            () -> testCashInMaintainsBalanceIntegrity());
        
        CoreTestFramework.runTest("Cash In With Negative Amount", 
            () -> testCashInWithNegativeAmount());
        
        CoreTestFramework.runTest("User Service Has DataStore Reference", 
            () -> testUserServiceHasDataStoreReference());
        
        CoreTestFramework.runTest("Cash In Returns Non-Empty Result", 
            () -> testCashInReturnsNonEmptyResult());
        
        CoreTestFramework.printTestSummary();
    }
    
    /**
     * Main method to run tests
     */
    public static void main(String[] args) {
        User_serviceTestCore test = new User_serviceTestCore();
        test.runAllTests();
    }
}
