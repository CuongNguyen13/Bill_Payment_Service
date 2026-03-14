package test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dataStore.DataStore;
import entity.Account;
import entity.Bill;

/**
 * Mock DataStore class for testing purposes
 * This allows tests to be isolated from the CSV file system
 */
public class MockDataStore extends DataStore {

	public boolean saveToCSVCalled = false;
	public boolean reloadFromCSVCalled = false;

	public MockDataStore() {
		// Initialize with mock data instead of loading from CSV
		this.accounts = new Account("ACC001", new BigDecimal("5000.00"));
		this.bills = new ArrayList<>();
	}

	@Override
	public void saveToCSV() {
		saveToCSVCalled = true;
		// Mock implementation - does not actually write to CSV
	}

	@Override
	public void reloadFromCSV() {
		reloadFromCSVCalled = true;
		// Mock implementation - does not actually read from CSV
	}

	/**
	 * Reset the mock flags for tracking method calls
	 */
	public void resetMockFlags() {
		saveToCSVCalled = false;
		reloadFromCSVCalled = false;
	}

}
