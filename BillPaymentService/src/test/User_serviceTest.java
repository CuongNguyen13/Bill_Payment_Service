package test;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;
import service.User_service;

/**
 * Unit tests for User_service class using TDD approach
 */
public class User_serviceTest {

	private User_service userService;
	private MockDataStore mockDataStore;

	@Before
	public void setUp() {
		mockDataStore = new MockDataStore();
		userService = new User_service(mockDataStore);
	}

	// Tests for cashIn method
	@Test
	public void testCashIn_ShouldIncreaseBalance() {
		// Given: Initial balance is 1000.00
		BigDecimal initialBalance = new BigDecimal("1000.00");
		mockDataStore.accounts.setBalance(initialBalance);
		BigDecimal cashInAmount = new BigDecimal("500.00");

		// When: Cash in money
		String result = userService.cashIn(cashInAmount);

		// Then: Balance should increase
		BigDecimal expectedBalance = new BigDecimal("1500.00");
		assertEquals(expectedBalance, mockDataStore.accounts.getBalance());
	}

	@Test
	public void testCashIn_ShouldReturnCorrectBalanceMessage() {
		// Given: Account with initial balance
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));
		BigDecimal cashInAmount = new BigDecimal("250.00");

		// When: Cash in money
		String result = userService.cashIn(cashInAmount);

		// Then: Result should contain balance message
		assertTrue(result.contains("Your available balance:"));
		assertTrue(result.contains("1250.00"));
	}

	@Test
	public void testCashIn_ShouldHandleSmallAmounts() {
		// Given: Account with initial balance and small cash in amount
		mockDataStore.accounts.setBalance(new BigDecimal("100.00"));
		BigDecimal cashInAmount = new BigDecimal("0.01");

		// When: Cash in small amount
		String result = userService.cashIn(cashInAmount);

		// Then: Balance should increase by small amount
		assertEquals(new BigDecimal("100.01"), mockDataStore.accounts.getBalance());
	}

	@Test
	public void testCashIn_ShouldHandleLargeAmounts() {
		// Given: Account with initial balance and large cash in amount
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));
		BigDecimal cashInAmount = new BigDecimal("99999.99");

		// When: Cash in large amount
		String result = userService.cashIn(cashInAmount);

		// Then: Balance should increase by large amount
		assertEquals(new BigDecimal("100999.99"), mockDataStore.accounts.getBalance());
	}

	@Test
	public void testCashIn_ShouldHandleZeroStartingBalance() {
		// Given: Account with zero balance
		mockDataStore.accounts.setBalance(new BigDecimal("0.00"));
		BigDecimal cashInAmount = new BigDecimal("500.00");

		// When: Cash in money
		String result = userService.cashIn(cashInAmount);

		// Then: Balance should be equal to cash in amount
		assertEquals(new BigDecimal("500.00"), mockDataStore.accounts.getBalance());
	}

	@Test
	public void testCashIn_ShouldPersistDataToCSV() {
		// Given: Account with initial balance
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));
		BigDecimal cashInAmount = new BigDecimal("300.00");

		// When: Cash in money
		userService.cashIn(cashInAmount);

		// Then: Should call saveToCSV
		assertTrue(mockDataStore.saveToCSVCalled);
	}

	@Test
	public void testCashIn_ShouldAccumulateMultipleCashIns() {
		// Given: Account with initial balance
		mockDataStore.accounts.setBalance(new BigDecimal("1000.00"));

		// When: Multiple cash ins
		userService.cashIn(new BigDecimal("100.00"));
		userService.cashIn(new BigDecimal("200.00"));
		userService.cashIn(new BigDecimal("150.00"));

		// Then: Balance should be sum of all cash ins plus initial
		assertEquals(new BigDecimal("1450.00"), mockDataStore.accounts.getBalance());
	}

	@Test
	public void testCashIn_ShouldPreservePrecision() {
		// Given: Account with balance containing decimals
		mockDataStore.accounts.setBalance(new BigDecimal("1000.50"));
		BigDecimal cashInAmount = new BigDecimal("250.75");

		// When: Cash in money
		userService.cashIn(cashInAmount);

		// Then: Precision should be maintained
		assertEquals(new BigDecimal("1251.25"), mockDataStore.accounts.getBalance());
	}

}
