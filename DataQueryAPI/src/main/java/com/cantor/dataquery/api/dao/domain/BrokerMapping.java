package com.cantor.dataquery.api.dao.domain;

public class BrokerMapping {
	private String fundAccount;
	private String name;
	private String counterpartyNickname;
	private String accountNumber;
	private String counterpartyName;
	private String dtcCode;
	private String nsccsymbol;
	private int counterpartyId;
	private int id;

	public String getFundAccount() {
		return fundAccount;
	}

	public void setFundAccount(String fundAccount) {
		this.fundAccount = fundAccount;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCounterpartyNickname() {
		return counterpartyNickname;
	}

	public void setCounterpartyNickname(String counterpartyNickname) {
		this.counterpartyNickname = counterpartyNickname;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCounterpartyName() {
		return counterpartyName;
	}

	public void setCounterpartyName(String counterpartyName) {
		this.counterpartyName = counterpartyName;
	}

	public String getDtcCode() {
		return dtcCode;
	}

	public void setDtcCode(String dtcCode) {
		this.dtcCode = dtcCode;
	}

	public String getNsccsymbol() {
		return nsccsymbol;
	}

	public void setNsccsymbol(String nsccsymbol) {
		this.nsccsymbol = nsccsymbol;
	}

	public int getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(int counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

}
