package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

import com.cantor.dataquery.api.utils.DataQueryUtils;

public class P3CashJournals {

	@Column(name = "ACCT_NBR")
	private String accountNbr;
	@Column(name = "CCURRENCY")
	private String currency;
	@Column(name = "SOURCE_PROGRAM")
	private String sourceProgram;
	@Column(name = "DIVIDEND_CUSIP_NUMBER")
	private String dividendCusipNumber;
	@Column(name = "DESCRIPTION")
	private String description;
	@Column(name = "AMOUNT")
	private String amount;
	@Column(name = "ACCT_TYPE")
	private String accountType;
	@Column(name = "ENTRY_DATE")
	private String entryDate;
	@Column(name = "SEQ_NBR")
	private String seqNbr;
	@Column(name = "TRADE_DATE")
	private String tradeDate;
	@Column(name = "TRADE_NBR")
	private String tradeNbr;
	@Column(name = "REC_TYPE")
	private String recType;
	@Column(name = "ENTRY_TYPE")
	private String entryType;
	@Column(name = "USERID")
	private String userId;
	@Column(name = "TERMINAL_ID")
	private String terminalId;
	@Column(name = "ENT_DATE")
	private String entDate;
	@Column(name = "DIVTAX_TYPE")
	private String divtaxType;
	@Column(name = "WIHTAX_IND")
	private String wihtaxInd;
	@Column(name = "MERGE_ENTRY")
	private String mergeEntry;
	@Column(name = "HOLD_FLAG")
	private String holdFlag;

	public P3CashJournals() {
		super();
	}

	public P3CashJournals(String accountNbr, String currency, String sourceProgram, String dividendCusipNumber,
			String description, String amount, String accountType, String entryDate, String seqNbr, String tradeDate,
			String tradeNbr, String recType, String entryType, String userId, String terminalId, String entDate,
			String divtaxType, String wihtaxInd, String mergeEntry, String holdFlag) {
		super();
		this.accountNbr = accountNbr;
		this.currency = currency;
		this.sourceProgram = sourceProgram;
		this.dividendCusipNumber = dividendCusipNumber;
		this.description = description;
		this.amount = amount;
		this.accountType = accountType;
		this.entryDate = entryDate;
		this.seqNbr = seqNbr;
		this.tradeDate = tradeDate;
		this.tradeNbr = tradeNbr;
		this.recType = recType;
		this.entryType = entryType;
		this.userId = userId;
		this.terminalId = terminalId;
		this.entDate = entDate;
		this.divtaxType = divtaxType;
		this.wihtaxInd = wihtaxInd;
		this.mergeEntry = mergeEntry;
		this.holdFlag = holdFlag;
	}

	public String getAccountNbr() {
		return accountNbr;
	}

	public void setAccountNbr(String accountNbr) {
		this.accountNbr = accountNbr;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getSourceProgram() {
		return sourceProgram;
	}

	public void setSourceProgram(String sourceProgram) {
		this.sourceProgram = sourceProgram;
	}

	public String getDividendCusipNumber() {
		return dividendCusipNumber;
	}

	public void setDividendCusipNumber(String dividendCusipNumber) {
		this.dividendCusipNumber = dividendCusipNumber;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = DataQueryUtils.getFormattedNumber(amount);
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getEntryDate() {
		return entryDate;
	}

	public void setEntryDate(String entryDate) {
		this.entryDate = entryDate;
	}

	public String getSeqNbr() {
		return seqNbr;
	}

	public void setSeqNbr(String seqNbr) {
		this.seqNbr = seqNbr;
	}

	public String getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(String tradeDate) {
		this.tradeDate = tradeDate;
	}

	public String getTradeNbr() {
		return tradeNbr;
	}

	public void setTradeNbr(String tradeNbr) {
		this.tradeNbr = tradeNbr;
	}

	public String getRecType() {
		return recType;
	}

	public void setRecType(String recType) {
		this.recType = recType;
	}

	public String getEntryType() {
		return entryType;
	}

	public void setEntryType(String entryType) {
		this.entryType = entryType;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getTerminalId() {
		return terminalId;
	}

	public void setTerminalId(String terminalId) {
		this.terminalId = terminalId;
	}

	public String getEntDate() {
		return entDate;
	}

	public void setEntDate(String entDate) {
		this.entDate = entDate;
	}

	public String getDivtaxType() {
		return divtaxType;
	}

	public void setDivtaxType(String divtaxType) {
		this.divtaxType = divtaxType;
	}

	public String getWihtaxInd() {
		return wihtaxInd;
	}

	public void setWihtaxInd(String wihtaxInd) {
		this.wihtaxInd = wihtaxInd;
	}

	public String getMergeEntry() {
		return mergeEntry;
	}

	public void setMergeEntry(String mergeEntry) {
		this.mergeEntry = mergeEntry;
	}

	public String getHoldFlag() {
		return holdFlag;
	}

	public void setHoldFlag(String holdFlag) {
		this.holdFlag = holdFlag;
	}

}
