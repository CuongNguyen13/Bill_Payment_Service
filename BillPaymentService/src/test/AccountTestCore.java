package test;

import java.math.BigDecimal;
import entity.Account;
import test.CoreTestFramework;

/**
 * Unit Tests for Account Entity - Using Java Core (No JUnit)
 * Tests account creation, getters, setters, and various balance scenarios
 */
public class AccountTestCore {
    
    private Account account;
    
    /**
     * Setup test data before each test
     */
    private void setUp() {
        account = new Account("ACC001", new BigDecimal("1000.00"));
    }
    
    /**
     * Test: Account constructor should initialize properties correctly
     */
    public void testAccountConstructor() {
        setUp();
        CoreTestFramework.assertEquals("ACC001", account.getId());
        CoreTestFramework.assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }
    
    /**
     * Test: setId should update account ID
     */
    public void testSetId() {
        setUp();
        account.setId("ACC002");
        CoreTestFramework.assertEquals("ACC002", account.getId());
    }
    
    /**
     * Test: setBalance should update balance
     */
    public void testSetBalance() {
        setUp();
        account.setBalance(new BigDecimal("2000.00"));
        CoreTestFramework.assertEquals(new BigDecimal("2000.00"), account.getBalance());
    }
    
    /**
     * Test: Account with zero balance
     */
    public void testAccountWithZeroBalance() {
        Account zeroAccount = new Account("ACC004", new BigDecimal("0.00"));
        CoreTestFramework.assertEquals(new BigDecimal("0.00"), zeroAccount.getBalance());
    }
    
    /**
     * Test: Account with negative balance
     */
    public void testAccountWithNegativeBalance() {
        Account negativeAccount = new Account("ACC005", new BigDecimal("-100.00"));
        CoreTestFramework.assertEquals(new BigDecimal("-100.00"), negativeAccount.getBalance());
    }
    
    /**
     * Test: Balance addition using BigDecimal
     */
    public void testAccountBalanceAddition() {
        setUp();
        BigDecimal initialBalance = account.getBalance();
        BigDecimal newBalance = initialBalance.add(new BigDecimal("500.00"));
        account.setBalance(newBalance);
        CoreTestFramework.assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }
    
    /**
     * Test: Balance subtraction using BigDecimal
     */
    public void testAccountBalanceSubtraction() {
        setUp();
        BigDecimal initialBalance = account.getBalance();
        BigDecimal newBalance = initialBalance.subtract(new BigDecimal("300.00"));
        account.setBalance(newBalance);
        CoreTestFramework.assertEquals(new BigDecimal("700.00"), account.getBalance());
    }
    
    /**
     * Test: Multiple accounts with different balances
     */
    public void testMultipleAccountsWithVariousBalances() {
        Account acc1 = new Account("ACC001", new BigDecimal("100.00"));
        Account acc2 = new Account("ACC002", new BigDecimal("0.01"));
        Account acc3 = new Account("ACC003", new BigDecimal("999999.99"));
        
        CoreTestFramework.assertEquals(new BigDecimal("100.00"), acc1.getBalance());
        CoreTestFramework.assertEquals(new BigDecimal("0.01"), acc2.getBalance());
        CoreTestFramework.assertEquals(new BigDecimal("999999.99"), acc3.getBalance());
    }
    
    /**
     * Test: Account ID is not null
     */
    public void testAccountIdNotNull() {
        setUp();
        CoreTestFramework.assertNotNull(account.getId());
    }
    
    /**
     * Test: Account balance is not null
     */
    public void testAccountBalanceNotNull() {
        setUp();
        CoreTestFramework.assertNotNull(account.getBalance());
    }
    
    /**
     * Test: Compare account balances
     */
    public void testCompareAccountBalances() {
        Account acc1 = new Account("ACC001", new BigDecimal("1000.00"));
        Account acc2 = new Account("ACC002", new BigDecimal("2000.00"));
        
        CoreTestFramework.assertTrue(acc1.getBalance().compareTo(acc2.getBalance()) < 0);
        CoreTestFramework.assertTrue(acc2.getBalance().compareTo(acc1.getBalance()) > 0);
    }
    
    /**
     * Test: BigDecimal precision is maintained
     */
    public void testBigDecimalPrecision() {
        Account acc = new Account("ACC001", new BigDecimal("123.456"));
        BigDecimal balance = acc.getBalance();
        String balanceStr = balance.toPlainString();
        CoreTestFramework.assertEquals("123.456", balanceStr);
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("ACCOUNT ENTITY TESTS (Core Java)");
        System.out.println("═".repeat(60));
        
        CoreTestFramework.resetCounters();
        
        CoreTestFramework.runTest("Account Constructor Initialization", 
            () -> testAccountConstructor());
        
        CoreTestFramework.runTest("Set Account ID", 
            () -> testSetId());
        
        CoreTestFramework.runTest("Set Account Balance", 
            () -> testSetBalance());
        
        CoreTestFramework.runTest("Account With Zero Balance", 
            () -> testAccountWithZeroBalance());
        
        CoreTestFramework.runTest("Account With Negative Balance", 
            () -> testAccountWithNegativeBalance());
        
        CoreTestFramework.runTest("Balance Addition", 
            () -> testAccountBalanceAddition());
        
        CoreTestFramework.runTest("Balance Subtraction", 
            () -> testAccountBalanceSubtraction());
        
        CoreTestFramework.runTest("Multiple Accounts With Various Balances", 
            () -> testMultipleAccountsWithVariousBalances());
        
        CoreTestFramework.runTest("Account ID Not Null", 
            () -> testAccountIdNotNull());
        
        CoreTestFramework.runTest("Account Balance Not Null", 
            () -> testAccountBalanceNotNull());
        
        CoreTestFramework.runTest("Compare Account Balances", 
            () -> testCompareAccountBalances());
        
        CoreTestFramework.runTest("BigDecimal Precision Maintained", 
            () -> testBigDecimalPrecision());
        
        CoreTestFramework.printTestSummary();
    }
    
    /**
     * Main method to run tests
     */
    public static void main(String[] args) {
        AccountTestCore test = new AccountTestCore();
        test.runAllTests();
    }
}
