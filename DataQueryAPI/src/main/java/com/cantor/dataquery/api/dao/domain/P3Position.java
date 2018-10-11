package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

import com.cantor.dataquery.api.utils.DataQueryUtils;

public class P3Position {

	@Column(name = "ACCT_NBR")
	private String accountNumber;
	@Column(name = "CUSIP_NUMBER")
	private String cusipNumber;
	@Column(name = "ACCT_TYPE")
	private String accountType;
	@Column(name = "TradeDateQuantity")
	private String tradeDateQuantity;
	@Column(name = "SettleDateQuantity")
	private String settleDateQuantity;
	@Column(name = "Currency")
	private String currency;

	public P3Position() {
		super();
	}

	public P3Position(String accountNumber, String cusipNumber, String accountType, String tradeDateQuantity,
			String settleDateQuantity, String currency) {
		super();
		this.accountNumber = accountNumber;
		this.cusipNumber = cusipNumber;
		this.accountType = accountType;
		this.tradeDateQuantity = tradeDateQuantity;
		this.settleDateQuantity = settleDateQuantity;
		this.currency = currency;
	}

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
		this.tradeDateQuantity = DataQueryUtils.getFormattedNumber(tradeDateQuantity);
	}

	public String getSettleDateQuantity() {
		return settleDateQuantity;
	}

	public void setSettleDateQuantity(String settleDateQuantity) {
		this.settleDateQuantity = DataQueryUtils.getFormattedNumber(settleDateQuantity);
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

}
