package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

import com.cantor.dataquery.api.utils.DataQueryUtils;

public class CPBBillingClientDetail {

	@Column(name = "ClientName")
	private String clientName;
	@Column(name = "Account")
	private String account;
	@Column(name = "TradeDate")
	private String tradeDate;
	@Column(name = "SettlementDate")
	private String settlementDate;
	@Column(name = "BillType")
	private String billType;
	@Column(name = "BillCategory")
	private String billCategory;
	@Column(name = "B/Y")
	private String bOrY;
	@Column(name = "CUSIP")
	private String cusip;
	@Column(name = "Currency")
	private String currency;
	@Column(name = "TRADE ID")
	private String tradeId;
	@Column(name = "Quantity")
	private String quantity;
	@Column(name = "BillQuantity")
	private String billQuantity;
	@Column(name = "NET_AMOUNT")
	private String netAmount;
	@Column(name = "Fee")
	private String fee;
	@Column(name = "BROKER_NAME")
	private String brokerName;

	public CPBBillingClientDetail() {
		super();
	}

	public CPBBillingClientDetail(String clientName, String account, String tradeDate, String settlementDate,
			String billType, String billCategory, String bOrY, String cusip, String currency, String tradeId,
			String quantity, String billQuantity, String netAmount, String fee, String brokerName) {
		super();
		this.clientName = clientName;
		this.account = account;
		this.tradeDate = tradeDate;
		this.settlementDate = settlementDate;
		this.billType = billType;
		this.billCategory = billCategory;
		this.bOrY = bOrY;
		this.cusip = cusip;
		this.currency = currency;
		this.tradeId = tradeId;
		this.quantity = quantity;
		this.billQuantity = billQuantity;
		this.netAmount = netAmount;
		this.fee = fee;
		this.brokerName = brokerName;
	}

	public String getClientName() {
		return clientName;
	}

	public void setClientName(String clientName) {
		this.clientName = clientName;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(String tradeDate) {
		this.tradeDate = tradeDate;
	}

	public String getSettlementDate() {
		return settlementDate;
	}

	public void setSettlementDate(String settlementDate) {
		this.settlementDate = settlementDate;
	}

	public String getBillType() {
		return billType;
	}

	public void setBillType(String billType) {
		this.billType = billType;
	}

	public String getBillCategory() {
		return billCategory;
	}

	public void setBillCategory(String billCategory) {
		this.billCategory = billCategory;
	}

	public String getbOrY() {
		return bOrY;
	}

	public void setbOrY(String bOrY) {
		this.bOrY = bOrY;
	}

	public String getCusip() {
		return cusip;
	}

	public void setCusip(String cusip) {
		this.cusip = cusip;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getTradeId() {
		return tradeId;
	}

	public void setTradeId(String tradeId) {
		this.tradeId = tradeId;
	}

	public String getQuantity() {
		return quantity;
	}

	public void setQuantity(String quantity) {
		this.quantity = DataQueryUtils.getFormattedNumber(quantity);
	}

	public String getBillQuantity() {
		return billQuantity;
	}

	public void setBillQuantity(String billQuantity) {
		this.billQuantity = DataQueryUtils.getFormattedNumber(billQuantity);
	}

	public String getNetAmount() {
		return netAmount;
	}

	public void setNetAmount(String netAmount) {
		this.netAmount = DataQueryUtils.getFormattedNumber(netAmount);
	}

	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public String getBrokerName() {
		return brokerName;
	}

	public void setBrokerName(String brokerName) {
		this.brokerName = brokerName;
	}

}
