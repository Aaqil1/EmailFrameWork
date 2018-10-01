package com.cantor.dataquery.api.dao.domain;

public class P3Position {

	private String accountNumber;
	private String cusipNumber;
	private String accountType;
	private String tradeDateQuantity;
	private String settleDateQuantity;
	private String currency;

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCusipNumber() {
		return cusipNumber;
	}

	public void setCusipNumber(String cusipNumber) {
		this.cusipNumber = cusipNumber;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getTradeDateQuantity() {
		return tradeDateQuantity;
	}

	public void setTradeDateQuantity(String tradeDateQuantity) {
		this.tradeDateQuantity = tradeDateQuantity;
	}

	public String getSettleDateQuantity() {
		return settleDateQuantity;
	}

	public void setSettleDateQuantity(String settleDateQuantity) {
		this.settleDateQuantity = settleDateQuantity;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

}
