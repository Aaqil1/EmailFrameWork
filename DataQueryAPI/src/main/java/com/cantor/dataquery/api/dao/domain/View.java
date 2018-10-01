package com.cantor.dataquery.api.dao.domain;

import java.sql.Timestamp;

public class View {
	private int viewId;
	private String viewName;
	private String underlyingSQL;
	private Timestamp createdOn;
	private String createdBy;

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
