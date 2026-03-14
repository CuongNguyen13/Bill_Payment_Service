package dataStore;

import entity.Account;
import entity.Bill;
import java.util.List;

public class DataStore {
	private CSVDataStore csvDataStore;
	public Account accounts;
	public List<Bill> bills;
	
	public DataStore() {
		// Initialize CSV data store and load data from CSV files
		csvDataStore = new CSVDataStore();
		this.accounts = csvDataStore.getAccount();
		this.bills = csvDataStore.getBills();
	}
	
	/**
	 * Save all data to CSV files
	 */
	public void saveToCSV() {
		csvDataStore.saveToCSV();
	}
	
	/**
	 * Reload data from CSV files
	 */
	public void reloadFromCSV() {
		csvDataStore.loadFromCSV();
		this.accounts = csvDataStore.getAccount();
		this.bills = csvDataStore.getBills();
	}
}
