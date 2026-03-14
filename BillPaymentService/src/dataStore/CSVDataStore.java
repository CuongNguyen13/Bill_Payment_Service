package dataStore;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import entity.Account;
import entity.Bill;

public class CSVDataStore {
    
    private static final String ACCOUNTS_CSV = "accounts.csv";
    private static final String BILLS_CSV = "bills.csv";
    
    private Account account;
    private List<Bill> bills;
    
    public CSVDataStore() {
        this.bills = new ArrayList<>();
        loadFromCSV();
    }
    
    /**
     * Load data from CSV files
     */
    public void loadFromCSV() {
        loadAccountsFromCSV();
        loadBillsFromCSV();
    }
    
    /**
     * Load accounts from CSV file
     */
    private void loadAccountsFromCSV() {
        List<Map<String, String>> rows = CSVUtils.readCSV(ACCOUNTS_CSV);
        if (!rows.isEmpty()) {
            Map<String, String> row = rows.get(0);
            String id = row.get("id");
            BigDecimal balance = new BigDecimal(row.get("balance"));
            this.account = new Account(id, balance);
        }
    }
    
    /**
     * Load bills from CSV file
     */
    private void loadBillsFromCSV() {
        List<Map<String, String>> rows = CSVUtils.readCSV(BILLS_CSV);
        this.bills.clear();
        
        for (Map<String, String> row : rows) {
            String id = row.get("id");
            String name = row.get("name");
            String provider = row.get("provider");
            int status = Integer.parseInt(row.get("status"));
            BigDecimal amount = new BigDecimal(row.get("amount"));
            LocalDate dueDate = LocalDate.parse(row.get("dueDate"));
            String accountId = row.get("accountId");
            
            Bill bill = new Bill(id, name, provider, status, amount, dueDate, accountId);
            this.bills.add(bill);
        }
    }
    
    /**
     * Save account to CSV file
     */
    public void saveAccountToCSV() {
        List<Map<String, String>> rows = new ArrayList<>();
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", account.getId());
        row.put("balance", account.getBalance().toString());
        rows.add(row);
        
        CSVUtils.writeCSV(ACCOUNTS_CSV, rows);
    }
    
    /**
     * Save bills to CSV file
     */
    public void saveBillsToCSV() {
        List<Map<String, String>> rows = new ArrayList<>();
        
        for (Bill bill : bills) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("id", bill.getId());
            row.put("name", bill.getName());
            row.put("provider", bill.getProvider());
            row.put("status", String.valueOf(bill.getStatus()));
            row.put("amount", bill.getAmount().toString());
            row.put("dueDate", bill.getDueDate().toString());
            row.put("accountId", bill.getAccountId());
            rows.add(row);
        }
        
        CSVUtils.writeCSV(BILLS_CSV, rows);
    }
    
    /**
     * Save all data to CSV files
     */
    public void saveToCSV() {
        saveAccountToCSV();
        saveBillsToCSV();
    }
    
    // Getters
    public Account getAccount() {
        return account;
    }
    
    public List<Bill> getBills() {
        return bills;
    }
}
