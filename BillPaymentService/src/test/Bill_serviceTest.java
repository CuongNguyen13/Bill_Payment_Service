package test;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;
import service.Bill_service;

/**
 * Unit tests for Bill_service class using TDD approach
 */
public class Bill_serviceTest {

	private Bill_service billService;
	private MockDataStore mockDataStore;

	@Before
	public void setUp() {
		mockDataStore = new MockDataStore();
		billService = new Bill_service(mockDataStore);
	}

	// Tests for getBillsForAccount method
	@Test
	public void testGetBillsForAccount_ShouldReturnOnlyUnpaidBills() {
		// Given: Account has multiple bills with different statuses
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 90, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Gas", "Gas Co", 1, new BigDecimal("75.00"), LocalDate.of(2026, 3, 25), accountId));

		// When: Get bills for account
		List<Bill> result = billService.getBillsForAccount(accountId);

		// Then: Should return only unpaid bills (status = 1)
		assertEquals(2, result.size());
		assertTrue(result.stream().allMatch(b -> b.getStatus() == 1));
	}

	@Test
	public void testGetBillsForAccount_ShouldReturnEmptyListForInvalidAccountId() {
		// Given: No bills for account
		String accountId = "ACC999";

		// When: Get bills for non-existent account
		List<Bill> result = billService.getBillsForAccount(accountId);

		// Then: Should return empty list
		assertEquals(0, result.size());
	}

	@Test
	public void testGetBillsForAccount_ShouldNotReturnPaidBills() {
		// Given: Account has paid and unpaid bills
		String accountId = "ACC002";
		mockDataStore.bills.add(new Bill("BILL004", "Internet", "ISP", 1, new BigDecimal("60.00"), LocalDate.of(2026, 3, 22), accountId));
		mockDataStore.bills.add(new Bill("BILL005", "Phone", "Telecom", 90, new BigDecimal("40.00"), LocalDate.of(2026, 3, 18), accountId));

		// When: Get bills for account
		List<Bill> result = billService.getBillsForAccount(accountId);

		// Then: Should return only unpaid bill
		assertEquals(1, result.size());
		assertEquals("Internet", result.get(0).getName());
	}

	// Tests for payBill method
	@Test
	public void testPayBill_ShouldSuccessfullyPayBill() {
		// Given: Valid unpaid bill and sufficient balance
		String billId = "BILL001";
		BigDecimal initialBalance = new BigDecimal("1000.00");
		BigDecimal billAmount = new BigDecimal("100.00");
		mockDataStore.accounts.setBalance(initialBalance);
		mockDataStore.bills.add(new Bill(billId, "Electricity", "Electric Co", 1, billAmount, LocalDate.of(2026, 3, 20), "ACC001"));

		// When: Pay the bill
		String result = billService.payBill(billId);

		// Then: Payment should be successful
		assertTrue(result.contains("Payment has been completed"));
		assertEquals(new BigDecimal("900.00"), mockDataStore.accounts.getBalance());
		Bill paidBill = mockDataStore.bills.get(0);
		assertEquals(90, paidBill.getStatus()); // Status should be success
	}

	@Test
	public void testPayBill_ShouldFailForNonExistentBill() {
		// Given: Non-existent bill ID
		String billId = "INVALID_ID";

		// When: Try to pay non-existent bill
		String result = billService.payBill(billId);

		// Then: Should return error message
		assertTrue(result.contains("Not found a bill"));
	}

	@Test
	public void testPayBill_ShouldFailForAlreadyPaidBill() {
		// Given: Already paid bill
		String billId = "BILL002";
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));
		mockDataStore.bills.add(new Bill(billId, "Water", "Water Co", 90, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), "ACC001"));

		// When: Try to pay already paid bill
		String result = billService.payBill(billId);

		// Then: Should return error message
		assertTrue(result.contains("Sorry"));
	}

	@Test
	public void testPayBill_ShouldFailForInsufficientBalance() {
		// Given: Bill exists but balance is insufficient
		String billId = "BILL003";
		BigDecimal billAmount = new BigDecimal("100.00");
		mockDataStore.accounts.setBalance(new BigDecimal("50.00"));
		mockDataStore.bills.add(new Bill(billId, "Gas", "Gas Co", 1, billAmount, LocalDate.of(2026, 3, 25), "ACC001"));

		// When: Try to pay bill with insufficient balance
		String result = billService.payBill(billId);

		// Then: Should return insufficient funds message
		assertTrue(result.contains("Sorry"));
		assertEquals(new BigDecimal("50.00"), mockDataStore.accounts.getBalance()); // Balance unchanged
	}

	@Test
	public void testPayBill_ShouldUpdateBillStatus() {
		// Given: Valid unpaid bill
		String billId = "BILL004";
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));
		Bill bill = new Bill(billId, "Internet", "ISP", 1, new BigDecimal("60.00"), LocalDate.of(2026, 3, 22), "ACC001");
		mockDataStore.bills.add(bill);

		// When: Pay the bill
		billService.payBill(billId);

		// Then: Bill status should be 90 (success)
		assertEquals(90, mockDataStore.bills.get(0).getStatus());
	}

	// Tests for payBills method
	@Test
	public void testPayBills_ShouldSuccessfullyPayMultipleBills() {
		// Given: Multiple unpaid bills and sufficient balance
		String accountId = "ACC001";
		BigDecimal initialBalance = new BigDecimal("500.00");
		mockDataStore.accounts.setBalance(initialBalance);
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 1, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Gas", "Gas Co", 1, new BigDecimal("75.00"), LocalDate.of(2026, 3, 25), accountId));

		List<String> billIds = Arrays.asList("BILL001", "BILL002", "BILL003");

		// When: Pay multiple bills
		String result = billService.payBills(billIds);

		// Then: All bills should be paid successfully
		assertTrue(result.contains("Payment has been completed"));
		assertEquals(new BigDecimal("275.00"), mockDataStore.accounts.getBalance());
		mockDataStore.bills.forEach(bill -> assertEquals(90, bill.getStatus()));
	}

	@Test
	public void testPayBills_ShouldFailWithInsufficientBalance() {
		// Given: Multiple bills but insufficient balance
		String accountId = "ACC001";
		mockDataStore.accounts.setBalance(new BigDecimal("100.00"));
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 1, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));

		List<String> billIds = Arrays.asList("BILL001", "BILL002");

		// When: Try to pay bills with insufficient balance
		String result = billService.payBills(billIds);

		// Then: Should return insufficient funds message
		assertTrue(result.contains("Sorry"));
		assertEquals(new BigDecimal("100.00"), mockDataStore.accounts.getBalance()); // Balance unchanged
		mockDataStore.bills.forEach(bill -> assertEquals(1, bill.getStatus())); // Status unchanged
	}

	@Test
	public void testPayBills_ShouldFailWithNoValidBills() {
		// Given: No valid unpaid bills with provided IDs
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));

		List<String> billIds = Arrays.asList("INVALID_ID_1", "INVALID_ID_2");

		// When: Try to pay with invalid bill IDs
		String result = billService.payBills(billIds);

		// Then: Should return error message
		assertTrue(result.contains("Sorry"));
	}

	@Test
	public void testPayBills_ShouldIgnorePaidBills() {
		// Given: Mix of paid and unpaid bills
		String accountId = "ACC001";
		mockDataStore.accounts.setBalance(new BigDecimal("500.00"));
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 90, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 1, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));

		List<String> billIds = Arrays.asList("BILL001", "BILL002");

		// When: Try to pay bills
		String result = billService.payBills(billIds);

		// Then: Should only pay unpaid bills
		assertTrue(result.contains("Payment has been completed"));
		assertEquals(new BigDecimal("450.00"), mockDataStore.accounts.getBalance());
	}

	// Tests for getOverdueBills method
	@Test
	public void testGetOverdueBills_ShouldReturnOnlyOverdueBills() {
		// Given: Account has bills with different statuses
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 3, new BigDecimal("50.00"), LocalDate.of(2026, 2, 15), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Gas", "Gas Co", 3, new BigDecimal("75.00"), LocalDate.of(2026, 2, 25), accountId));

		// When: Get overdue bills
		List<Bill> result = billService.getOverdueBills(accountId);

		// Then: Should return only overdue bills (status = 3)
		assertEquals(2, result.size());
		assertTrue(result.stream().allMatch(b -> b.getStatus() == 3));
	}

	@Test
	public void testGetOverdueBills_ShouldReturnEmptyListWhenNoOverdueBills() {
		// Given: Account has no overdue bills
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 90, new BigDecimal("50.00"), LocalDate.of(2026, 2, 15), accountId));

		// When: Get overdue bills
		List<Bill> result = billService.getOverdueBills(accountId);

		// Then: Should return empty list
		assertEquals(0, result.size());
	}

	// Tests for getBillsByProvider method
	@Test
	public void testGetBillsByProvider_ShouldReturnBillsFromSpecificProvider() {
		// Given: Account has bills from multiple providers
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 1, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Electricity", "Electric Co", 90, new BigDecimal("120.00"), LocalDate.of(2026, 2, 20), accountId));

		// When: Get bills from specific provider
		List<Bill> result = billService.getBillsByProvider(accountId, "Electric Co");

		// Then: Should return only bills from that provider
		assertEquals(2, result.size());
		assertTrue(result.stream().allMatch(b -> b.getProvider().equals("Electric Co")));
	}

	@Test
	public void testGetBillsByProvider_ShouldReturnEmptyListForNonExistentProvider() {
		// Given: Account has bills from some providers
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));

		// When: Get bills from non-existent provider
		List<Bill> result = billService.getBillsByProvider(accountId, "Unknown Co");

		// Then: Should return empty list
		assertEquals(0, result.size());
	}

	// Tests for getBillsByStatus method
	@Test
	public void testGetBillsByStatus_ShouldReturnFormattedBillsList() {
		// Given: Account has bills with different statuses
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 90, new BigDecimal("50.00"), LocalDate.of(2026, 3, 15), accountId));

		// When: Get bills by status
		List<String> result = billService.getBillsByStatus(accountId);

		// Then: Should return formatted list with header and bills
		assertTrue(result.size() >= 2); // Header + at least one bill
		assertTrue(result.get(0).contains("No.")); // Header should be present
	}

	@Test
	public void testGetBillsByStatus_ShouldIncludeHeaderRow() {
		// Given: Account with bills
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));

		// When: Get bills by status
		List<String> result = billService.getBillsByStatus(accountId);

		// Then: First row should be header
		String header = result.get(0);
		assertTrue(header.contains("No."));
		assertTrue(header.contains("Amount"));
		assertTrue(header.contains("Payment Date"));
		assertTrue(header.contains("State"));
		assertTrue(header.contains("Bill Id"));
	}

	// Tests for getBillsByDueDate method
	@Test
	public void testGetBillsByDueDate_ShouldReturnOverdueBillsSortedByDueDate() {
		// Given: Account has overdue bills with different due dates
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 3, new BigDecimal("100.00"), LocalDate.of(2026, 3, 10), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 3, new BigDecimal("50.00"), LocalDate.of(2026, 3, 05), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Gas", "Gas Co", 3, new BigDecimal("75.00"), LocalDate.of(2026, 3, 15), accountId));

		// When: Get bills by due date
		List<Bill> result = billService.getBillsByDueDate(accountId);

		// Then: Should return overdue bills sorted by due date in ascending order
		assertEquals(3, result.size());
		assertTrue(result.get(0).getDueDate().compareTo(result.get(1).getDueDate()) <= 0);
		assertTrue(result.get(1).getDueDate().compareTo(result.get(2).getDueDate()) <= 0);
	}

	@Test
	public void testGetBillsByDueDate_ShouldReturnOnlyOverdueBills() {
		// Given: Account has bills with different statuses
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));
		mockDataStore.bills.add(new Bill("BILL002", "Water", "Water Co", 3, new BigDecimal("50.00"), LocalDate.of(2026, 2, 15), accountId));
		mockDataStore.bills.add(new Bill("BILL003", "Gas", "Gas Co", 90, new BigDecimal("75.00"), LocalDate.of(2026, 2, 25), accountId));

		// When: Get bills by due date
		List<Bill> result = billService.getBillsByDueDate(accountId);

		// Then: Should return only overdue bills
		assertEquals(1, result.size());
		assertEquals(3, result.get(0).getStatus());
	}

	@Test
	public void testGetBillsByDueDate_ShouldReturnEmptyListWhenNoOverdueBills() {
		// Given: Account has no overdue bills
		String accountId = "ACC001";
		mockDataStore.bills.add(new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"), LocalDate.of(2026, 3, 20), accountId));

		// When: Get bills by due date
		List<Bill> result = billService.getBillsByDueDate(accountId);

		// Then: Should return empty list
		assertEquals(0, result.size());
	}

}
