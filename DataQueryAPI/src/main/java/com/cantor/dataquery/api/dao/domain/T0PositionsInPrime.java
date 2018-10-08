package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

public class T0PositionsInPrime {

	@Column(name = "CUSIP_NUMBER")
	private String cusipNumber;
	@Column(name = "ACCT_NBR")
	private String accountNumber;
	@Column(name = "ACCT_TYPE_NAME")
	private String accountTypeName;
	@Column(name = "TRADE_QUANTITY")
	private String tradeQuantity;

	public T0PositionsInPrime() {
		super();
	}

	public T0PositionsInPrime(String cusipNumber, String accountNumber, String accountTypeName, String tradeQuantity) {
		super();
		this.cusipNumber = cusipNumber;
		this.accountNumber = accountNumber;
		this.accountTypeName = accountTypeName;
		this.tradeQuantity = tradeQuantity;
	}

	public String getCusipNumber() {
		return cusipNumber;
	}

	public void setCusipNumber(String cusipNumber) {
		this.cusipNumber = cusipNumber;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getAccountTypeName() {
		return accountTypeName;
	}

	public void setAccountTypeName(String accountTypeName) {
		this.accountTypeName = accountTypeName;
	}

	public String getTradeQuantity() {
		return tradeQuantity;
	}

	public void setTradeQuantity(String tradeQuantity) {
		this.tradeQuantity = tradeQuantity;
	}

}
