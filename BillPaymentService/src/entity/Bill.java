package entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bill {
	
	private String id;
	private String name;
	private String provider;
	private int status; // 1: unpaid, 90: success, 3: overdue, 02: failed, 10: pending
	private BigDecimal amount;
	private LocalDate dueDate;
	private String accountId;
	
	
	
	public Bill(String id, String name, String provider, int status, BigDecimal amount, LocalDate dueDate,
			String accountId) {
		super();
		this.id = id;
		this.name = name;
		this.provider = provider;
		this.status = status;
		this.amount = amount;
		this.dueDate = dueDate;
		this.accountId = accountId;
	}
	
	
	public String getProvider() {
		return provider;
	}

	public void setProvider(String provider) {
		this.provider = provider;
	}

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	public int getStatus() {
		return status;
	}
	
	public String getStatusByString() {
		String statusString = "";
		switch (status) {
		case 1:
			statusString = "unpaid";
			break;
		case 90:
			statusString = "success";
			break;
		case 3:
			statusString = "overdue";
			break;
		case 02:
			statusString = "failed";
			break;
		case 10:
			statusString = "pending";
			break;
		default:
			statusString = "unknown";
	}
		return statusString;
	}
	public void setStatus(int status) {
		this.status = status;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public LocalDate getDueDate() {
		return dueDate;
	}
	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}
	public String getAccountId() {
		return accountId;
	}
	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	//create toString method for bill and convert status to string and due date to string
	@Override
	public String toString() {
		String statusString = "";
		switch (status) {
			case 1:
				statusString = "unpaid";
				break;
			case 90:
				statusString = "success";
				break;
			case 3:
				statusString = "overdue";
				break;
			case 02:
				statusString = "failed";
				break;
			case 10:
				statusString = "pending";
				break;
			default:
				statusString = "unknown";
		}
		return "Bill [id=" + id + ", name=" + name + ", provider=" + provider + ", status=" + statusString
				+ ", amount=" + amount + ", dueDate=" + dueDate.toString() + ", accountId=" + accountId + "]" + "\n";
	}
	
}
