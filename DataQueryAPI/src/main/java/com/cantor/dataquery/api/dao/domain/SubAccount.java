package com.cantor.dataquery.api.dao.domain;

import java.util.Date;

public class SubAccount {

	private String name;
	private String acctNbr;
	private String gsecClientNbr;
	private String shortName;
	private String sbsMargin;
	private String dvp;
	private Date dateOpened;
	private Date dateClosed;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAcctNbr() {
		return acctNbr;
	}

	public void setAcctNbr(String acctNbr) {
		this.acctNbr = acctNbr;
	}

	public String getGsecClientNbr() {
		return gsecClientNbr;
	}

	public void setGsecClientNbr(String gsecClientNbr) {
		this.gsecClientNbr = gsecClientNbr;
	}

	public String getShortName() {
		return shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public String getSbsMargin() {
		return sbsMargin;
	}

	public void setSbsMargin(String sbsMargin) {
		this.sbsMargin = sbsMargin;
	}

	public String getDvp() {
		return dvp;
	}

	public void setDvp(String dvp) {
		this.dvp = dvp;
	}

	public Date getDateOpened() {
		return dateOpened;
	}

	public void setDateOpened(Date dateOpened) {
		this.dateOpened = dateOpened;
	}

	public Date getDateClosed() {
		return dateClosed;
	}

	public void setDateClosed(Date dateClosed) {
		this.dateClosed = dateClosed;
	}

}
