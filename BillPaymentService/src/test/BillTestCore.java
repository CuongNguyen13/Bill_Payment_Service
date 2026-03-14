package test;

import java.math.BigDecimal;
import java.time.LocalDate;
import entity.Bill;
import test.CoreTestFramework;

/**
 * Unit Tests for Bill Entity - Using Java Core (No JUnit)
 * Tests bill creation, getters, setters, status changes, and date comparisons
 */
public class BillTestCore {
    
    private Bill bill;
    
    /**
     * Setup test data before each test
     */
    private void setUp() {
        bill = new Bill("BILL001", "Electricity", "Electric Co", 1, 
                       new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), "ACC001");
    }
    
    /**
     * Test: Bill constructor should initialize all properties
     */
    public void testBillConstructor() {
        setUp();
        CoreTestFramework.assertEquals("BILL001", bill.getId());
        CoreTestFramework.assertEquals("Electricity", bill.getName());
        CoreTestFramework.assertEquals("Electric Co", bill.getProvider());
        CoreTestFramework.assertEquals(1, bill.getStatus());
        CoreTestFramework.assertEquals(new BigDecimal("100.00"), bill.getAmount());
        CoreTestFramework.assertEquals(LocalDate.of(2026, 3, 20), bill.getDueDate());
        CoreTestFramework.assertEquals("ACC001", bill.getAccountId());
    }
    
    /**
     * Test: setId should update bill ID
     */
    public void testSetId() {
        setUp();
        bill.setId("BILL002");
        CoreTestFramework.assertEquals("BILL002", bill.getId());
    }
    
    /**
     * Test: setName should update bill name
     */
    public void testSetName() {
        setUp();
        bill.setName("Water");
        CoreTestFramework.assertEquals("Water", bill.getName());
    }
    
    /**
     * Test: setProvider should update provider
     */
    public void testSetProvider() {
        setUp();
        bill.setProvider("Water Co");
        CoreTestFramework.assertEquals("Water Co", bill.getProvider());
    }
    
    /**
     * Test: setStatus should update bill status
     */
    public void testSetStatus() {
        setUp();
        bill.setStatus(90);
        CoreTestFramework.assertEquals(90, bill.getStatus());
    }
    
    /**
     * Test: setAmount should update bill amount
     */
    public void testSetAmount() {
        setUp();
        bill.setAmount(new BigDecimal("150.00"));
        CoreTestFramework.assertEquals(new BigDecimal("150.00"), bill.getAmount());
    }
    
    /**
     * Test: setDueDate should update due date
     */
    public void testSetDueDate() {
        setUp();
        LocalDate newDate = LocalDate.of(2026, 4, 15);
        bill.setDueDate(newDate);
        CoreTestFramework.assertEquals(newDate, bill.getDueDate());
    }
    
    /**
     * Test: setAccountId should update account ID
     */
    public void testSetAccountId() {
        setUp();
        bill.setAccountId("ACC002");
        CoreTestFramework.assertEquals("ACC002", bill.getAccountId());
    }
    
    /**
     * Test: Bill status transitions (1 = Unpaid, 90 = Paid/Success)
     */
    public void testBillStatusTransitions() {
        setUp();
        CoreTestFramework.assertEquals(1, bill.getStatus());
        
        bill.setStatus(90);
        CoreTestFramework.assertEquals(90, bill.getStatus());
    }
    
    /**
     * Test: Bill amount with various values
     */
    public void testBillWithVariousAmounts() {
        Bill bill1 = new Bill("BILL001", "Electricity", "EVN", 1, 
                             new BigDecimal("0.01"), LocalDate.now(), "ACC001");
        Bill bill2 = new Bill("BILL002", "Internet", "Viettel", 1, 
                             new BigDecimal("999999.99"), LocalDate.now(), "ACC001");
        Bill bill3 = new Bill("BILL003", "Phone", "Mobifone", 1, 
                             new BigDecimal("0.00"), LocalDate.now(), "ACC001");
        
        CoreTestFramework.assertEquals(new BigDecimal("0.01"), bill1.getAmount());
        CoreTestFramework.assertEquals(new BigDecimal("999999.99"), bill2.getAmount());
        CoreTestFramework.assertEquals(new BigDecimal("0.00"), bill3.getAmount());
    }
    
    /**
     * Test: Compare bill amounts
     */
    public void testCompareBillAmounts() {
        Bill bill1 = new Bill("BILL001", "Electricity", "EVN", 1, 
                             new BigDecimal("100.00"), LocalDate.now(), "ACC001");
        Bill bill2 = new Bill("BILL002", "Internet", "Viettel", 1, 
                             new BigDecimal("200.00"), LocalDate.now(), "ACC001");
        
        CoreTestFramework.assertTrue(bill1.getAmount().compareTo(bill2.getAmount()) < 0);
        CoreTestFramework.assertTrue(bill2.getAmount().compareTo(bill1.getAmount()) > 0);
    }
    
    /**
     * Test: Due date comparison (today vs future vs past)
     */
    public void testDueDateComparison() {
        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(5);
        LocalDate past = today.minusDays(5);
        
        Bill billToday = new Bill("BILL001", "Electricity", "EVN", 1, 
                                 new BigDecimal("100.00"), today, "ACC001");
        Bill billFuture = new Bill("BILL002", "Internet", "Viettel", 1, 
                                  new BigDecimal("100.00"), future, "ACC001");
        Bill billPast = new Bill("BILL003", "Phone", "Mobifone", 1, 
                                new BigDecimal("100.00"), past, "ACC001");
        
        CoreTestFramework.assertTrue(billToday.getDueDate().isBefore(billFuture.getDueDate()));
        CoreTestFramework.assertTrue(billPast.getDueDate().isBefore(billToday.getDueDate()));
    }
    
    /**
     * Test: Bill ID is not null
     */
    public void testBillIdNotNull() {
        setUp();
        CoreTestFramework.assertNotNull(bill.getId());
    }
    
    /**
     * Test: Bill amount is not null
     */
    public void testBillAmountNotNull() {
        setUp();
        CoreTestFramework.assertNotNull(bill.getAmount());
    }
    
    /**
     * Test: Bill due date is not null
     */
    public void testBillDueDateNotNull() {
        setUp();
        CoreTestFramework.assertNotNull(bill.getDueDate());
    }
    
    /**
     * Test: Multiple bills for the same account
     */
    public void testMultipleBillsForSameAccount() {
        Bill bill1 = new Bill("BILL001", "Electricity", "EVN", 1, 
                             new BigDecimal("500000"), LocalDate.of(2026, 3, 25), "ACC001");
        Bill bill2 = new Bill("BILL002", "Internet", "Viettel", 1, 
                             new BigDecimal("300000"), LocalDate.of(2026, 4, 1), "ACC001");
        Bill bill3 = new Bill("BILL003", "Phone", "Mobifone", 1, 
                             new BigDecimal("200000"), LocalDate.of(2026, 3, 22), "ACC001");
        
        CoreTestFramework.assertEquals("ACC001", bill1.getAccountId());
        CoreTestFramework.assertEquals("ACC001", bill2.getAccountId());
        CoreTestFramework.assertEquals("ACC001", bill3.getAccountId());
    }
    
    /**
     * Test: Bill with zero amount
     */
    public void testBillWithZeroAmount() {
        Bill zeroBill = new Bill("BILL001", "Free Service", "Provider", 1, 
                                new BigDecimal("0.00"), LocalDate.now(), "ACC001");
        CoreTestFramework.assertEquals(new BigDecimal("0.00"), zeroBill.getAmount());
    }
    
    /**
     * Test: Update bill multiple times
     */
    public void testUpdateBillMultipleTimes() {
        setUp();
        
        // First update
        bill.setStatus(90);
        bill.setAmount(new BigDecimal("150.00"));
        CoreTestFramework.assertEquals(90, bill.getStatus());
        CoreTestFramework.assertEquals(new BigDecimal("150.00"), bill.getAmount());
        
        // Second update
        bill.setProvider("New Provider");
        bill.setName("New Bill Name");
        CoreTestFramework.assertEquals("New Provider", bill.getProvider());
        CoreTestFramework.assertEquals("New Bill Name", bill.getName());
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("BILL ENTITY TESTS (Core Java)");
        System.out.println("═".repeat(60));
        
        CoreTestFramework.resetCounters();
        
        CoreTestFramework.runTest("Bill Constructor Initialization", 
            () -> testBillConstructor());
        
        CoreTestFramework.runTest("Set Bill ID", 
            () -> testSetId());
        
        CoreTestFramework.runTest("Set Bill Name", 
            () -> testSetName());
        
        CoreTestFramework.runTest("Set Bill Provider", 
            () -> testSetProvider());
        
        CoreTestFramework.runTest("Set Bill Status", 
            () -> testSetStatus());
        
        CoreTestFramework.runTest("Set Bill Amount", 
            () -> testSetAmount());
        
        CoreTestFramework.runTest("Set Bill Due Date", 
            () -> testSetDueDate());
        
        CoreTestFramework.runTest("Set Bill Account ID", 
            () -> testSetAccountId());
        
        CoreTestFramework.runTest("Bill Status Transitions", 
            () -> testBillStatusTransitions());
        
        CoreTestFramework.runTest("Bill With Various Amounts", 
            () -> testBillWithVariousAmounts());
        
        CoreTestFramework.runTest("Compare Bill Amounts", 
            () -> testCompareBillAmounts());
        
        CoreTestFramework.runTest("Due Date Comparison", 
            () -> testDueDateComparison());
        
        CoreTestFramework.runTest("Bill ID Not Null", 
            () -> testBillIdNotNull());
        
        CoreTestFramework.runTest("Bill Amount Not Null", 
            () -> testBillAmountNotNull());
        
        CoreTestFramework.runTest("Bill Due Date Not Null", 
            () -> testBillDueDateNotNull());
        
        CoreTestFramework.runTest("Multiple Bills For Same Account", 
            () -> testMultipleBillsForSameAccount());
        
        CoreTestFramework.runTest("Bill With Zero Amount", 
            () -> testBillWithZeroAmount());
        
        CoreTestFramework.runTest("Update Bill Multiple Times", 
            () -> testUpdateBillMultipleTimes());
        
        CoreTestFramework.printTestSummary();
    }
    
    /**
     * Main method to run tests
     */
    public static void main(String[] args) {
        BillTestCore test = new BillTestCore();
        test.runAllTests();
    }
}
