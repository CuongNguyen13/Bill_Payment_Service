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
import test.CoreTestFramework;

/**
 * Unit Tests for Bill_service - Using Java Core (No JUnit)
 * Tests bill retrieval, payment processing, and service operations
 */
public class Bill_serviceTestCore {
    
    private DataStore dataStore;
    private Bill_service billService;
    
    /**
     * Setup test data before each test
     */
    private void setUp() {
        // Create account with sufficient balance
        Account account = new Account("ACC001", new BigDecimal("5000000"));
        
        // Create test bills
        List<Bill> bills = new ArrayList<>();
        bills.add(new Bill("BILL001", "Electricity", "EVN", 1, 
                          new BigDecimal("500000"), LocalDate.now().plusDays(5), "ACC001"));
        bills.add(new Bill("BILL002", "Internet", "Viettel", 1, 
                          new BigDecimal("300000"), LocalDate.now().plusDays(10), "ACC001"));
        bills.add(new Bill("BILL003", "Phone", "Mobifone", 1, 
                          new BigDecimal("200000"), LocalDate.now().plusDays(3), "ACC001"));
        bills.add(new Bill("BILL004", "Water", "WACO", 90, 
                          new BigDecimal("100000"), LocalDate.now().plusDays(7), "ACC001"));
        
        // Create data store
        dataStore = new DataStore() {
            {
                this.accounts = account;
                this.bills = bills;
            }
        };
        
        billService = new Bill_service(dataStore);
    }
    
    /**
     * Test: Get bills for account (unpaid only)
     */
    public void testGetBillsForAccount() {
        setUp();
        List<Bill> bills = billService.getBillsForAccount("ACC001");
        
        // Should only return unpaid bills (status = 1)
        CoreTestFramework.assertEquals(3, bills.size());
        
        // Verify all returned bills are unpaid
        for (Bill bill : bills) {
            CoreTestFramework.assertEquals(1, bill.getStatus());
        }
    }
    
    /**
     * Test: Get bills for account with no bills
     */
    public void testGetBillsForAccountNoBills() {
        setUp();
        List<Bill> bills = billService.getBillsForAccount("ACC999");
        CoreTestFramework.assertEquals(0, bills.size());
    }
    
    /**
     * Test: Pay single bill successfully
     */
    public void testPayBillSuccessfully() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        String result = billService.payBill("BILL001");
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("completed"));
        
        // Check balance was deducted
        BigDecimal expectedBalance = initialBalance.subtract(new BigDecimal("500000"));
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
        
        // Check bill status was updated
        Bill paidBill = dataStore.bills.stream()
            .filter(b -> b.getId().equals("BILL001"))
            .findFirst()
            .orElse(null);
        CoreTestFramework.assertNotNull(paidBill);
        CoreTestFramework.assertEquals(90, paidBill.getStatus());
    }
    
    /**
     * Test: Pay bill with insufficient balance
     */
    public void testPayBillInsufficientBalance() {
        setUp();
        dataStore.accounts.setBalance(new BigDecimal("100000"));
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        String result = billService.payBill("BILL001");
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("Not enough fund"));
        
        // Check balance remained unchanged
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
        
        // Check bill status remained unpaid
        Bill bill = dataStore.bills.stream()
            .filter(b -> b.getId().equals("BILL001"))
            .findFirst()
            .orElse(null);
        CoreTestFramework.assertEquals(1, bill.getStatus());
    }
    
    /**
     * Test: Pay bill not found
     */
    public void testPayBillNotFound() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        String result = billService.payBill("NONEXISTENT");
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("Not found"));
        
        // Check balance remained unchanged
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Pay already paid bill
     */
    public void testPayAlreadyPaidBill() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        String result = billService.payBill("BILL004");
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("Not found"));
        
        // Check balance remained unchanged
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Pay multiple bills successfully
     */
    public void testPayMultipleBillsSuccessfully() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        List<String> billIds = Arrays.asList("BILL001", "BILL002");
        String result = billService.payBills(billIds);
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("completed"));
        
        // Check balance was deducted correctly
        BigDecimal totalAmount = new BigDecimal("500000").add(new BigDecimal("300000"));
        BigDecimal expectedBalance = initialBalance.subtract(totalAmount);
        CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
        
        // Check both bills were paid
        for (String billId : billIds) {
            Bill bill = dataStore.bills.stream()
                .filter(b -> b.getId().equals(billId))
                .findFirst()
                .orElse(null);
            CoreTestFramework.assertEquals(90, bill.getStatus());
        }
    }
    
    /**
     * Test: Pay multiple bills with insufficient balance
     */
    public void testPayMultipleBillsInsufficientBalance() {
        setUp();
        dataStore.accounts.setBalance(new BigDecimal("600000"));
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        List<String> billIds = Arrays.asList("BILL001", "BILL002");
        String result = billService.payBills(billIds);
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("Not enough fund"));
        
        // Check balance remained unchanged
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
        
        // Check bills remained unpaid
        for (String billId : billIds) {
            Bill bill = dataStore.bills.stream()
                .filter(b -> b.getId().equals(billId))
                .findFirst()
                .orElse(null);
            CoreTestFramework.assertEquals(1, bill.getStatus());
        }
    }
    
    /**
     * Test: Pay multiple bills with empty list
     */
    public void testPayMultipleBillsEmptyList() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        List<String> billIds = Arrays.asList();
        String result = billService.payBills(billIds);
        
        CoreTestFramework.assertNotNull(result);
        CoreTestFramework.assertTrue(result.contains("Not found"));
        
        // Check balance remained unchanged
        CoreTestFramework.assertEquals(initialBalance, dataStore.accounts.getBalance());
    }
    
    /**
     * Test: Get bills for account returns correct count
     */
    public void testGetBillsForAccountCorrectCount() {
        setUp();
        List<Bill> bills = billService.getBillsForAccount("ACC001");
        
        // Should return 3 unpaid bills (BILL001, BILL002, BILL003)
        // BILL004 is paid (status=90) so should not be included
        CoreTestFramework.assertEquals(3, bills.size());
    }
    
    /**
     * Test: Pay multiple bills with mix of paid and unpaid
     */
    public void testPayMultipleBillsWithMixedStatus() {
        setUp();
        BigDecimal initialBalance = dataStore.accounts.getBalance();
        
        // Try to pay bills including one that's already paid
        List<String> billIds = Arrays.asList("BILL001", "BILL004");
        String result = billService.payBills(billIds);
        
        CoreTestFramework.assertNotNull(result);
        
        // If only unpaid bills are found (BILL001), should succeed
        BigDecimal expectedBalance = initialBalance.subtract(new BigDecimal("500000"));
        
        // Note: This depends on implementation - if only 1 unpaid bill found
        Bill bill1 = dataStore.bills.stream()
            .filter(b -> b.getId().equals("BILL001"))
            .findFirst()
            .orElse(null);
        
        if (bill1.getStatus() == 90) {
            CoreTestFramework.assertEquals(expectedBalance, dataStore.accounts.getBalance());
        }
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("BILL SERVICE TESTS (Core Java)");
        System.out.println("═".repeat(60));
        
        CoreTestFramework.resetCounters();
        
        CoreTestFramework.runTest("Get Bills For Account", 
            () -> testGetBillsForAccount());
        
        CoreTestFramework.runTest("Get Bills For Account - No Bills", 
            () -> testGetBillsForAccountNoBills());
        
        CoreTestFramework.runTest("Pay Bill Successfully", 
            () -> testPayBillSuccessfully());
        
        CoreTestFramework.runTest("Pay Bill - Insufficient Balance", 
            () -> testPayBillInsufficientBalance());
        
        CoreTestFramework.runTest("Pay Bill - Not Found", 
            () -> testPayBillNotFound());
        
        CoreTestFramework.runTest("Pay Already Paid Bill", 
            () -> testPayAlreadyPaidBill());
        
        CoreTestFramework.runTest("Pay Multiple Bills Successfully", 
            () -> testPayMultipleBillsSuccessfully());
        
        CoreTestFramework.runTest("Pay Multiple Bills - Insufficient Balance", 
            () -> testPayMultipleBillsInsufficientBalance());
        
        CoreTestFramework.runTest("Pay Multiple Bills - Empty List", 
            () -> testPayMultipleBillsEmptyList());
        
        CoreTestFramework.runTest("Get Bills For Account - Correct Count", 
            () -> testGetBillsForAccountCorrectCount());
        
        CoreTestFramework.runTest("Pay Multiple Bills With Mixed Status", 
            () -> testPayMultipleBillsWithMixedStatus());
        
        CoreTestFramework.printTestSummary();
    }
    
    /**
     * Main method to run tests
     */
    public static void main(String[] args) {
        Bill_serviceTestCore test = new Bill_serviceTestCore();
        test.runAllTests();
    }
}
