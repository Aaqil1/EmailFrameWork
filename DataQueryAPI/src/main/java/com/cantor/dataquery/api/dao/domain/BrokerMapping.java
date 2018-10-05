package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

public class BrokerMapping {
	@Column(name = "FundAccount")
	private String fundAccount;
	@Column(name = "NAME")
	private String name;
	@Column(name = "CounterpartyNickname")
	private String counterpartyNickname;
	@Column(name = "AccountNumber")
	private String accountNumber;
	@Column(name = "CounterpartyName")
	private String counterpartyName;
	@Column(name = "DTCCode")
	private String dtcCode;
	@Column(name = "NSCCSymbol")
	private String nsccsymbol;
	@Column(name = "CounterpartyId")
	private int counterpartyId;
	@Column(name = "ID")
	private int id;

	public BrokerMapping() {
		super();
	}

	public BrokerMapping(String fundAccount, String name, String counterpartyNickname, String accountNumber,
			String counterpartyName, String dtcCode, String nsccsymbol, int counterpartyId, int id) {
		super();
		this.fundAccount = fundAccount;
		this.name = name;
		this.counterpartyNickname = counterpartyNickname;
		this.accountNumber = accountNumber;
		this.counterpartyName = counterpartyName;
		this.dtcCode = dtcCode;
		this.nsccsymbol = nsccsymbol;
		this.counterpartyId = counterpartyId;
		this.id = id;
	}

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
