package com.cantor.dataquery.api.dao.domain;

import java.sql.Date;

import javax.persistence.Column;

import com.cantor.dataquery.api.utils.DataQueryUtils;

public class P3Trade {
	@Column(name = "Cancel")
	private String cancel;
	@Column(name = "Acct")
	private String accountNbr;
	@Column(name = "Cusip")
	private String cusipNumber;
	@Column(name = "B/S")
	private String buySell;
	@Column(name = "Mkt")
	private String market;
	@Column(name = "Trd#")
	private String tradeNbr;
	@Column(name = "TrdDt")
	private Date tradeDate;
	@Column(name = "StlDt")
	private Date settleDate;
	@Column(name = "EntryDt")
	private Date entryDate;
	@Column(name = "Qty")
	private String quantity;
	@Column(name = "Principal")
	private String principalAmt;
	@Column(name = "Interest")
	private String tradeInterest;
	@Column(name = "Net")
	private String netAmount;
	@Column(name = "Price")
	private String price;
	@Column(name = "Factor")
	private String factor;
	@Column(name = "CouponYield")
	private String couponYield;
	@Column(name = "FactorDt")
	private Date factorDate;
	@Column(name = "Trailer")
	private String trailer;
	@Column(name = "OrigTradeNbr")
	private String origTradeNbr;
	@Column(name = "Contra")
	private String contra;
	@Column(name = "FrontAcct")
	private String frontAccount;
	@Column(name = "UserID")
	private String userId;
	@Column(name = "Entered By")
	private String enteredBy;
	@Column(name = "RR")
	private String rr;
	@Column(name = "CCY")
	private String currency;

	public P3Trade() {
		super();
	}

	public P3Trade(String cancel, String accountNbr, String cusipNumber, String buySell, String market, String tradeNbr,
			Date tradeDate, Date settleDate, Date entryDate, String quantity, String principalAmt, String tradeInterest,
			String netAmount, String price, String factor, String couponYield, Date factorDate, String trailer,
			String origTradeNbr, String contra, String frontAccount, String userId, String enteredBy, String rr,
			String currency) {
		super();
		this.cancel = cancel;
		this.accountNbr = accountNbr;
		this.cusipNumber = cusipNumber;
		this.buySell = buySell;
		this.market = market;
		this.tradeNbr = tradeNbr;
		this.tradeDate = tradeDate;
		this.settleDate = settleDate;
		this.entryDate = entryDate;
		this.quantity = quantity;
		this.principalAmt = principalAmt;
		this.tradeInterest = tradeInterest;
		this.netAmount = netAmount;
		this.price = price;
		this.factor = factor;
		this.couponYield = couponYield;
		this.factorDate = factorDate;
		this.trailer = trailer;
		this.origTradeNbr = origTradeNbr;
		this.contra = contra;
		this.frontAccount = frontAccount;
		this.userId = userId;
		this.enteredBy = enteredBy;
		this.rr = rr;
		this.currency = currency;
	}

	public String getCancel() {
		return cancel;
	}

	public void setCancel(String cancel) {
		this.cancel = cancel;
	}

	public String getAccountNbr() {
		return accountNbr;
	}

	public void setAccountNbr(String accountNbr) {
		this.accountNbr = accountNbr;
	}

	public String getCusipNumber() {
		return cusipNumber;
	}

	public void setCusipNumber(String cusipNumber) {
		this.cusipNumber = cusipNumber;
	}

	public String getBuySell() {
		return buySell;
	}

	public void setBuySell(String buySell) {
		this.buySell = buySell;
	}

	public String getMarket() {
		return market;
	}

	public void setMarket(String market) {
		this.market = market;
	}

	public String getTradeNbr() {
		return tradeNbr;
	}

	public void setTradeNbr(String tradeNbr) {
		this.tradeNbr = tradeNbr;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public Date getSettleDate() {
		return settleDate;
	}

	public void setSettleDate(Date settleDate) {
		this.settleDate = settleDate;
	}

	public Date getEntryDate() {
		return entryDate;
	}

	public void setEntryDate(Date entryDate) {
		this.entryDate = entryDate;
	}

	public String getQuantity() {
		return quantity;
	}

	public void setQuantity(String quantity) {
		this.quantity = DataQueryUtils.getFormattedNumber(quantity);
	}

	public String getPrincipalAmt() {
		return principalAmt;
	}

	public void setPrincipalAmt(String principalAmt) {
		this.principalAmt = DataQueryUtils.getFormattedNumber(principalAmt);
	}

	public String getTradeInterest() {
		return tradeInterest;
	}

	public void setTradeInterest(String tradeInterest) {
		this.tradeInterest = DataQueryUtils.getFormattedNumber(tradeInterest);
	}

	public String getNetAmount() {
		return netAmount;
	}

	public void setNetAmount(String netAmount) {
		this.netAmount = DataQueryUtils.getFormattedNumber(netAmount);
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getFactor() {
		return factor;
	}

	public void setFactor(String factor) {
		this.factor = factor;
	}

	public String getCouponYield() {
		return couponYield;
	}

	public void setCouponYield(String couponYield) {
		this.couponYield = couponYield;
	}

	public Date getFactorDate() {
		return factorDate;
	}

	public void setFactorDate(Date factorDate) {
		this.factorDate = factorDate;
	}

	public String getTrailer() {
		return trailer;
	}

	public void setTrailer(String trailer) {
		this.trailer = trailer;
	}

	public String getOrigTradeNbr() {
		return origTradeNbr;
	}

	public void setOrigTradeNbr(String origTradeNbr) {
		this.origTradeNbr = origTradeNbr;
	}

	public String getContra() {
		return contra;
	}

	public void setContra(String contra) {
		this.contra = contra;
	}

	public String getFrontAccount() {
		return frontAccount;
	}

	public void setFrontAccount(String frontAccount) {
		this.frontAccount = frontAccount;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getEnteredBy() {
		return enteredBy;
	}

	public void setEnteredBy(String enteredBy) {
		this.enteredBy = enteredBy;
	}

	public String getRr() {
		return rr;
	}

	public void setRr(String rr) {
		this.rr = rr;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

}
