package service;

import java.math.BigDecimal;

import dataStore.DataStore;

public class User_service {
	
	DataStore dataStore;
	
	public User_service(DataStore dataStore) {
		super();
		this.dataStore = dataStore;
	}
	
	public String cashIn(BigDecimal amount) {
		dataStore.accounts.setBalance(dataStore.accounts.getBalance().add(amount));
		// Save updated balance to CSV
		dataStore.saveToCSV();
		return "Your available balance: " + dataStore.accounts.getBalance();
	}
	
}
