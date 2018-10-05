package com.cantor.dataquery.api.dao.domain;

import java.util.Date;

import javax.persistence.Column;

public class SubAccount {

	@Column(name = "NAME")
	private String name;
	@Column(name = "ACCT_NBR")
	private String acctNbr;
	@Column(name = "GSEC_CLIENT_NBR")
	private String gsecClientNbr;
	@Column(name = "SHORT_NAME")
	private String shortName;
	@Column(name = "SBS_MARGIN")
	private String sbsMargin;
	@Column(name = "DVP")
	private String dvp;
	@Column(name = "DATE_OPENED")
	private Date dateOpened;
	@Column(name = "DATE_CLOSED")
	private Date dateClosed;

	public SubAccount() {
		super();
	}

	public SubAccount(String name, String acctNbr, String gsecClientNbr, String shortName, String sbsMargin, String dvp,
			Date dateOpened, Date dateClosed) {
		super();
		this.name = name;
		this.acctNbr = acctNbr;
		this.gsecClientNbr = gsecClientNbr;
		this.shortName = shortName;
		this.sbsMargin = sbsMargin;
		this.dvp = dvp;
		this.dateOpened = dateOpened;
		this.dateClosed = dateClosed;
	}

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
