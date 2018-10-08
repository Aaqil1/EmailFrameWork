package com.cantor.dataquery.api.dao.domain;

import java.sql.Timestamp;

import javax.persistence.Column;

public class View {
	@Column(name = "VIEW_ID")
	private int viewId;
	@Column(name = "VIEW_NAME")
	private String viewName;
	@Column(name = "UNDERLYING_SQL")
	private String underlyingSQL;
	@Column(name = "CREATED_ON")
	private Timestamp createdOn;
	@Column(name = "CREATED_BY")
	private String createdBy;

	public View() {
		super();
	}

	public View(int viewId, String viewName, String underlyingSQL, Timestamp createdOn, String createdBy) {
		super();
		this.viewId = viewId;
		this.viewName = viewName;
		this.underlyingSQL = underlyingSQL;
		this.createdOn = createdOn;
		this.createdBy = createdBy;
	}

	public int getViewId() {
		return viewId;
	}

	public void setViewId(int viewId) {
		this.viewId = viewId;
	}

	public String getViewName() {
		return viewName;
	}

	public void setViewName(String viewName) {
		this.viewName = viewName;
	}

	public String getUnderlyingSQL() {
		return underlyingSQL;
	}

	public void setUnderlyingSQL(String underlyingSQL) {
		this.underlyingSQL = underlyingSQL;
	}

	public Timestamp getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(Timestamp createdOn) {
		this.createdOn = createdOn;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

}
