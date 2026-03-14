package test;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.Before;
import org.junit.Test;

import entity.Bill;

/**
 * Unit tests for Bill entity class
 */
public class BillTest {

	private Bill bill;

	@Before
	public void setUp() {
		bill = new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"),
				LocalDate.of(2026, 3, 20), "ACC001");
	}

	// Tests for constructor and getters
	@Test
	public void testBillConstructor_ShouldInitializeAllProperties() {
		// Given: Bill created with constructor
		// When: Properties are accessed
		// Then: All properties should be correctly initialized
		assertEquals("BILL001", bill.getId());
		assertEquals("Electricity", bill.getName());
		assertEquals("Electric Co", bill.getProvider());
		assertEquals(1, bill.getStatus());
		assertEquals(new BigDecimal("100.00"), bill.getAmount());
		assertEquals(LocalDate.of(2026, 3, 20), bill.getDueDate());
		assertEquals("ACC001", bill.getAccountId());
	}

	// Tests for setters
	@Test
	public void testSetId_ShouldUpdateBillId() {
		// Given: Bill with initial ID
		// When: ID is changed
		bill.setId("BILL002");
		// Then: ID should be updated
		assertEquals("BILL002", bill.getId());
	}

	@Test
	public void testSetName_ShouldUpdateBillName() {
		// Given: Bill with initial name
		// When: Name is changed
		bill.setName("Water");
		// Then: Name should be updated
		assertEquals("Water", bill.getName());
	}

	@Test
	public void testSetProvider_ShouldUpdateProvider() {
		// Given: Bill with initial provider
		// When: Provider is changed
		bill.setProvider("Water Co");
		// Then: Provider should be updated
		assertEquals("Water Co", bill.getProvider());
	}

	@Test
	public void testSetStatus_ShouldUpdateStatus() {
		// Given: Bill with status 1 (unpaid)
		// When: Status is changed to 90 (success)
		bill.setStatus(90);
		// Then: Status should be updated
		assertEquals(90, bill.getStatus());
	}

	@Test
	public void testSetAmount_ShouldUpdateAmount() {
		// Given: Bill with initial amount
		// When: Amount is changed
		bill.setAmount(new BigDecimal("150.00"));
		// Then: Amount should be updated
		assertEquals(new BigDecimal("150.00"), bill.getAmount());
	}

	@Test
	public void testSetDueDate_ShouldUpdateDueDate() {
		// Given: Bill with initial due date
		// When: Due date is changed
		LocalDate newDate = LocalDate.of(2026, 4, 15);
		bill.setDueDate(newDate);
		// Then: Due date should be updated
		assertEquals(newDate, bill.getDueDate());
	}

	@Test
	public void testSetAccountId_ShouldUpdateAccountId() {
		// Given: Bill with initial account ID
		// When: Account ID is changed
		bill.setAccountId("ACC002");
		// Then: Account ID should be updated
		assertEquals("ACC002", bill.getAccountId());
	}

	// Tests for getStatusByString method
	@Test
	public void testGetStatusByString_ShouldReturnUnpaidForStatus1() {
		// Given: Bill with status 1
		bill.setStatus(1);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "unpaid"
		assertEquals("unpaid", result);
	}

	@Test
	public void testGetStatusByString_ShouldReturnSuccessForStatus90() {
		// Given: Bill with status 90
		bill.setStatus(90);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "success"
		assertEquals("success", result);
	}

	@Test
	public void testGetStatusByString_ShouldReturnOverdueForStatus3() {
		// Given: Bill with status 3
		bill.setStatus(3);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "overdue"
		assertEquals("overdue", result);
	}

	@Test
	public void testGetStatusByString_ShouldReturnFailedForStatus2() {
		// Given: Bill with status 2
		bill.setStatus(2);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "failed"
		assertEquals("failed", result);
	}

	@Test
	public void testGetStatusByString_ShouldReturnPendingForStatus10() {
		// Given: Bill with status 10
		bill.setStatus(10);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "pending"
		assertEquals("pending", result);
	}

	@Test
	public void testGetStatusByString_ShouldReturnUnknownForInvalidStatus() {
		// Given: Bill with invalid status
		bill.setStatus(999);
		// When: Status string is retrieved
		String result = bill.getStatusByString();
		// Then: Should return "unknown"
		assertEquals("unknown", result);
	}

	// Tests for BigDecimal amounts
	@Test
	public void testBillWithDecimalAmounts() {
		// Given: Bill created with various decimal amounts
		Bill bill1 = new Bill("BILL001", "Test1", "Provider1", 1, new BigDecimal("99.99"),
				LocalDate.now(), "ACC001");
		Bill bill2 = new Bill("BILL002", "Test2", "Provider2", 1, new BigDecimal("0.01"),
				LocalDate.now(), "ACC001");

		// When: Amounts are retrieved
		// Then: Precision should be maintained
		assertEquals(new BigDecimal("99.99"), bill1.getAmount());
		assertEquals(new BigDecimal("0.01"), bill2.getAmount());
	}

	// Tests for edge cases
	@Test
	public void testBillWithNullValues() {
		// Given: Bill created with null values (testing robustness)
		// When: Bill is created and null-safe methods are called
		// Then: No NullPointerException should be thrown
		try {
			Bill testBill = new Bill(null, null, null, 1, new BigDecimal("100.00"), LocalDate.now(), null);
			assertNull(testBill.getId());
			assertNull(testBill.getName());
			assertNull(testBill.getProvider());
		} catch (NullPointerException e) {
			fail("NullPointerException should not be thrown");
		}
	}

	@Test
	public void testBillEqualityWithSameData() {
		// Given: Two bills with same data
		Bill bill1 = new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"),
				LocalDate.of(2026, 3, 20), "ACC001");
		Bill bill2 = new Bill("BILL001", "Electricity", "Electric Co", 1, new BigDecimal("100.00"),
				LocalDate.of(2026, 3, 20), "ACC001");

		// When: Properties are compared
		// Then: They should have same values
		assertEquals(bill1.getId(), bill2.getId());
		assertEquals(bill1.getName(), bill2.getName());
		assertEquals(bill1.getProvider(), bill2.getProvider());
	}

}
