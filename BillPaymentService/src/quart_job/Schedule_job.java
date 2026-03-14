package quart_job;

import java.util.LinkedList;
import java.util.Queue;

import dataStore.DataStore;
import entity.Bill;
import service.Bill_service;

public class Schedule_job {
	
	private DataStore dataStore;
	private Bill_service billService = new Bill_service(dataStore);
	public Schedule_job(DataStore dataStore) {
		super();
		this.dataStore = dataStore;
	}
	

	//Stack to store the bill schedules by due date of dataStore.bills
	private Queue<Bill> billSchedule = new LinkedList<Bill>();
	
	//method to add bills to the schedule, and set bill status to 10 for scheduled
	public void addBillsToSchedule() {
		for (Bill bill : dataStore.bills) {
			if (bill.getStatus() == 1) { // only add unpaid bills to the schedule
				bill.setStatus(10); // set bill status to scheduled
				billSchedule.add(bill); // add bill to the schedule
			}
		}
		// Save updated data to CSV
		dataStore.saveToCSV();
	}
	
	//method to add bill by id to the schedule, and set bill status to 10 for scheduled
	public void addBillToSchedule(String billId) {
		for (Bill bill : dataStore.bills) {
			if (bill.getId().equals(billId) && bill.getStatus() == 1) { // only add unpaid bill to the schedule
				bill.setStatus(10); // set bill status to scheduled
				billSchedule.add(bill); // add bill to the schedule
				break; // stop searching after adding the bill to the schedule
			}
		}
		// Save updated data to CSV
		dataStore.saveToCSV();
	}

	//method to process the bill schedule with in put is 28/10/2020
	public void processBillSchedule(String date) {
		while (!billSchedule.isEmpty()) {
			Bill bill = billSchedule.peek();
			if (bill.getDueDate().toString().equals(date)) {
				System.out.println("Processing bill: " + bill.getName() + " with amount: " + bill.getAmount());
				billService.payBill(bill.getId()); // call the payBill method to process the bill payment
				billSchedule.poll(); // remove the bill from the schedule after processing
			} else {
				break; // stop processing if the due date does not match the input date
			}
		}
		// Save updated data to CSV after processing
		dataStore.saveToCSV();
	}	

}
