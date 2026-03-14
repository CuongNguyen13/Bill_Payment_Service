package app;

import dataStore.DataStore;
import service.Bill_service;
import service.Bill_serviceProxy;
import service.User_service;
import service.User_serviceProxy;
import transaction.TransactionManager;

public class App {

	public static void main(String[] args) {
		
		DataStore dataStore = new DataStore();
		TransactionManager transactionManager = new TransactionManager(dataStore);

		User_service userService = new User_service(dataStore);
		Bill_service billService = new Bill_service(dataStore);
		
		User_serviceProxy userServiceProxy = new User_serviceProxy(userService, transactionManager);
		Bill_serviceProxy billServiceProxy = new Bill_serviceProxy(billService, transactionManager);

		if (args.length == 0) {
			System.out.println("Command required");
			return;
		}
		
		String command = args[0];
		
		try {
			switch (command) {
			case "CASH_IN":
				String result = userServiceProxy.cashInWithTransaction(new java.math.BigDecimal(args[1]));
				System.out.println(result);
				break;
				
			case "LIST_BILL":
				System.out.println(billServiceProxy.getBillsForAccount(dataStore.accounts.getId()));
				break;
				
			case "PAY":
				String payResult = billServiceProxy.payBillWithTransaction(args[1]);
				System.out.println(payResult);
				break;
				
			case "SEARCH_BILL_BY_PROVIDER":
				System.out.println(billServiceProxy.getBillsByProvider(dataStore.accounts.getId(), args[1]));
				break;
				
			case "LIST_PAYMENT":
				System.out.println(billServiceProxy.getBillsByStatus(dataStore.accounts.getId()).toString());
				break;
			
			case "SCHEDULE":
				quart_job.Schedule_job scheduleJob = new quart_job.Schedule_job(dataStore);
				scheduleJob.addBillToSchedule(args[1]);
				scheduleJob.processBillSchedule(args[2]);
				break;
				
			case "DUE_DATE":
				System.out.println(billServiceProxy.getBillsByDueDate(dataStore.accounts.getId()));
				break;
				
			case "EXIT":
				System.exit(0);
				
			default:
				System.out.println("Unknown command: " + command);
			}
		} catch (Exception e) {
			System.err.println("Application error: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
