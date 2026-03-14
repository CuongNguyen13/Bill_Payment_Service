package app;

import dataStore.DataStore;
import service.Bill_service;
import service.User_service;

public class App {

	public static void main(String[] args) {

		DataStore dataStore = new DataStore();

		User_service userService = new User_service(dataStore);
		Bill_service billService = new Bill_service(dataStore);

		if (args.length == 0) {
			System.out.println("Command required");
			return;
		}
		String command = args[0];
		switch (command) {
		case "CASH_IN":
			userService.cashIn(new java.math.BigDecimal(args[1]));
			break;
		case "LIST_BILL":
			System.out.println(billService.getBillsForAccount(dataStore.accounts.getId()));
			break;
		case "PAY":
			billService.payBill(args[1]);
			break;
		case "SEARCH_BILL_BY_PROVIDER":
			System.err.println(billService.getBillsByProvider(dataStore.accounts.getId(), args[1]));
			break;
		case "LIST_PAYMENT":
			
			System.out.println(billService.getBillsByStatus(dataStore.accounts.getId()).toString());
		
			break;
		
		case "SCHEDULE":
			quart_job.Schedule_job scheduleJob = new quart_job.Schedule_job(dataStore);
			scheduleJob.addBillToSchedule(args[1]);
			scheduleJob.processBillSchedule(args[2]);
			break;
		case "DUE_DATE":
			System.out.println(billService.getBillsByDueDate(dataStore.accounts.getId()));
			break;
			
		case "EXIT":
			System.exit(0);
		default:
			System.out.println("Unknown command");
		}
	}
}
