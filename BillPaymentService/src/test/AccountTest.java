package test;

import static org.junit.Assert.*;

import java.math.BigDecimal;

import org.junit.Before;
import org.junit.Test;

import entity.Account;

/**
 * Unit tests for Account entity class
 */
public class AccountTest {

	private Account account;

	@Before
	public void setUp() {
		account = new Account("ACC001", new BigDecimal("1000.00"));
	}

	// Tests for constructor and getters
	@Test
	public void testAccountConstructor_ShouldInitializeProperties() {
		// Given: Account created with constructor
		// When: Properties are accessed
		// Then: All properties should be correctly initialized
		assertEquals("ACC001", account.getId());
		assertEquals(new BigDecimal("1000.00"), account.getBalance());
	}

	// Tests for setters
	@Test
	public void testSetId_ShouldUpdateAccountId() {
		// Given: Account with initial ID
		// When: ID is changed
		account.setId("ACC002");
		// Then: ID should be updated
		assertEquals("ACC002", account.getId());
	}

	@Test
	public void testSetBalance_ShouldUpdateBalance() {
		// Given: Account with initial balance
		// When: Balance is changed
		account.setBalance(new BigDecimal("2000.00"));
		// Then: Balance should be updated
		assertEquals(new BigDecimal("2000.00"), account.getBalance());
	}

	// Tests for BigDecimal precision
	@Test
	public void testAccountWithVariousBalances() {
		// Given: Accounts created with various balance values
		Account acc1 = new Account("ACC001", new BigDecimal("100.00"));
		Account acc2 = new Account("ACC002", new BigDecimal("0.01"));
		Account acc3 = new Account("ACC003", new BigDecimal("999999.99"));

		// When: Balances are retrieved
		// Then: Precision should be maintained
		assertEquals(new BigDecimal("100.00"), acc1.getBalance());
		assertEquals(new BigDecimal("0.01"), acc2.getBalance());
		assertEquals(new BigDecimal("999999.99"), acc3.getBalance());
	}

	@Test
	public void testAccountWithZeroBalance() {
		// Given: Account with zero balance
		Account zeroAccount = new Account("ACC004", new BigDecimal("0.00"));

		// When: Balance is retrieved
		// Then: Should be zero
		assertEquals(new BigDecimal("0.00"), zeroAccount.getBalance());
	}

	@Test
	public void testAccountWithNegativeBalance() {
		// Given: Account with negative balance (edge case)
		Account negativeAccount = new Account("ACC005", new BigDecimal("-100.00"));

		// When: Balance is retrieved
		// Then: Should be negative
		assertEquals(new BigDecimal("-100.00"), negativeAccount.getBalance());
	}

	@Test
	public void testAccountBalanceAddition() {
		// Given: Account with initial balance
		BigDecimal initialBalance = account.getBalance();

		// When: Balance is increased
		BigDecimal newBalance = initialBalance.add(new BigDecimal("500.00"));
		account.setBalance(newBalance);

		// Then: Balance should reflect the addition
		assertEquals(new BigDecimal("1500.00"), account.getBalance());
	}

	@Test
	public void testAccountBalanceSubtraction() {
		// Given: Account with initial balance
		// When: Balance is decreased
		BigDecimal newBalance = account.getBalance().subtract(new BigDecimal("200.00"));
		account.setBalance(newBalance);

		// Then: Balance should reflect the subtraction
		assertEquals(new BigDecimal("800.00"), account.getBalance());
	}

	@Test
	public void testAccountWithLargeBalance() {
		// Given: Account with very large balance
		Account largeAccount = new Account("ACC006", new BigDecimal("9999999999.99"));

		// When: Balance is retrieved
		// Then: Should maintain precision with large values
		assertEquals(new BigDecimal("9999999999.99"), largeAccount.getBalance());
	}

	@Test
	public void testMultipleAccountsIndependence() {
		// Given: Multiple accounts with different balances
		Account acc1 = new Account("ACC001", new BigDecimal("1000.00"));
		Account acc2 = new Account("ACC002", new BigDecimal("2000.00"));

		// When: First account balance is modified
		acc1.setBalance(new BigDecimal("500.00"));

		// Then: Second account balance should remain unchanged
		assertEquals(new BigDecimal("500.00"), acc1.getBalance());
		assertEquals(new BigDecimal("2000.00"), acc2.getBalance());
	}

	@Test
	public void testAccountBalanceComparison() {
		// Given: Account with balance
		// When: Balance is compared
		// Then: Comparison should work correctly
		assertTrue(account.getBalance().compareTo(new BigDecimal("999.99")) > 0);
		assertTrue(account.getBalance().compareTo(new BigDecimal("1000.00")) == 0);
		assertTrue(account.getBalance().compareTo(new BigDecimal("1000.01")) < 0);
	}

}
