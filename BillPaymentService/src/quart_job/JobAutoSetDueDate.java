package quart_job;

import dataStore.DataStore;
import entity.Bill;

public class JobAutoSetDueDate {
	//Job Auto set due date for bills compare with current date
	
	public void autoSetDueDate() {
		// Get current date
		String currentDate = java.time.LocalDate.now().toString();
		
		// Get all bills from data store
		DataStore dataStore = new DataStore();
		for (Bill bill : dataStore.bills) {
			// If bill due date is before current date, set bill status to overdue
			if (bill.getDueDate().toString().compareTo(currentDate) < 0) {
				bill.setStatus(3); // set bill status to overdue
			}
		}
	}
	
}
