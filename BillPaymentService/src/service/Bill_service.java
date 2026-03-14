package service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import dataStore.DataStore;
import entity.Bill;

public class Bill_service {

	private DataStore dataStore;

	public Bill_service(DataStore dataStore) {
		super();
		this.dataStore = dataStore;
	}
	
	//get all bills for the account
	public List<Bill> getBillsForAccount(String accountId) {
		return dataStore.bills.stream()
				.filter(bill -> bill.getAccountId().equals(accountId) && bill.getStatus() == 1)
				.collect(Collectors.toList());
	}
	
	//pay a bill by id
	public String payBill(String billId) {
		
		Bill bill = dataStore.bills.stream()
				.filter(b -> b.getId().equals(billId))
				.findFirst()
				.orElse(null);
		
		if (bill == null || bill.getStatus() != 1) { // check if bill exists and is unpaid
			return "Sorry! Not found a bill with such id";
		}
		
		if (dataStore.accounts.getBalance().compareTo(bill.getAmount()) < 0) { // check if balance is sufficient
			return "Sorry! Not enough fund to proceed with payment.";
		}
		
		dataStore.accounts.setBalance(dataStore.accounts.getBalance().subtract(bill.getAmount())); // deduct amount from balance
		bill.setStatus(90); // set bill status to success
		
		// Save updated data to CSV
		dataStore.saveToCSV();
		
		return "Payment has been completed for Bill with id" + billId;
	}
	
	//pay a bills by list of id
	//first check total amount of list bills. And compare with balance.	
	// if balance is sufficient, then pay all bills in the list. Otherwise, return error message.
	public String payBills(List<String> billIds) {
		List<Bill> billsToPay = dataStore.bills.stream()
				.filter(bill -> billIds.contains(bill.getId()) && bill.getStatus() == 1)
				.collect(Collectors.toList());
		
		if (billsToPay.isEmpty()) {
			return "Sorry! Not found any unpaid bills with the provided ids.";
		}
		
		BigDecimal totalAmount = billsToPay.stream()
				.map(Bill::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		
		if (dataStore.accounts.getBalance().compareTo(totalAmount) < 0) {
			return "Sorry! Not enough fund to proceed with payment.";
		}
		
		dataStore.accounts.setBalance(dataStore.accounts.getBalance().subtract(totalAmount)); // deduct total amount from balance
		billsToPay.forEach(bill -> bill.setStatus(90)); // set status of all bills to success
		
		// Save updated data to CSV
		dataStore.saveToCSV();
		
		return "Payment has been completed for Bills with ids: " + String.join(", ", billIds);
	}
	
	
	//get overdue bills
	public List<Bill> getOverdueBills(String accountId) {
		return dataStore.bills.stream()
				.filter(bill -> bill.getAccountId().equals(accountId) && bill.getStatus() == 3)
				.collect(Collectors.toList());
	}
	
	//get bills by provider
	public List<Bill> getBillsByProvider(String accountId, String provider) {
		return dataStore.bills.stream()
				.filter(bill -> bill.getAccountId().equals(accountId) && bill.getProvider().equals(provider))
				.collect(Collectors.toList());
	}
	
	//get list payment by status
	// status: 1: unpaid, 90: success, 3: overdue, 02: failed, 10: pending
	//format of data returned:
	///No. Amount Payment Date State Bill Id
	public List<String> getBillsByStatus(String accountId) {
		String header = String.format("%-5s %-10s %-15s %-10s %s \n", "No.", "Amount", "Payment Date", "State", "Bill Id");
		List<String> billsByStatus = dataStore.bills.stream()
				.filter(bill -> bill.getAccountId().equals(accountId))
				.map(bill -> String.format("%-5s %-10s %-15s %-10s %s \n", bill.getId(), bill.getAmount(), bill.getDueDate(), bill.getStatusByString(), bill.getId()))
				.collect(Collectors.toList());
		billsByStatus.add(0, header);
		return billsByStatus;
		
	}
	
	//get list of bills by due date
	//get by due by current date, and sort by due date in ascending order
	public List<Bill> getBillsByDueDate(String accountId) {
		return dataStore.bills.stream()
				.filter(bill -> bill.getAccountId().equals(accountId) && bill.getStatus() == 3)
				.sorted((b1, b2) -> b1.getDueDate().compareTo(b2.getDueDate()))
				.collect(Collectors.toList());
	}

	
}
