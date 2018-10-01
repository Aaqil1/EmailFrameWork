package com.cantor.dataquery.api.dao.domain;

import java.sql.Timestamp;

public class Params {
	private int viewId;
	private String paramLabel;
	private String paramName;
	private String paramType;
	private String isMandatory;
	private String defaultValueSQL;
	private String valueLookUpSQL;
	private String underlyingSQLFilter;
	private Timestamp createdOn;
	private String CreatedBy;

	public int getViewId() {
		return viewId;
	}

	public void setViewId(int viewId) {
		this.viewId = viewId;
	}

	public String getParamLabel() {
		return paramLabel;
	}

	public void setParamLabel(String paramLabel) {
		this.paramLabel = paramLabel;
	}

	public String getParamName() {
		return paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public String getParamType() {
		return paramType;
	}

	public void setParamType(String paramType) {
		this.paramType = paramType;
	}

	public String getIsMandatory() {
		return isMandatory;
	}

	public void setIsMandatory(String isMandatory) {
		this.isMandatory = isMandatory;
	}

	public String getDefaultValueSQL() {
		return defaultValueSQL;
	}

	public void setDefaultValueSQL(String defaultValueSQL) {
		this.defaultValueSQL = defaultValueSQL;
	}

	public String getValueLookUpSQL() {
		return valueLookUpSQL;
	}

	public void setValueLookUpSQL(String valueLookUpSQL) {
		this.valueLookUpSQL = valueLookUpSQL;
	}

	public String getUnderlyingSQLFilter() {
		return underlyingSQLFilter;
	}

	public void setUnderlyingSQLFilter(String underlyingSQLFilter) {
		this.underlyingSQLFilter = underlyingSQLFilter;
	}

	public Timestamp getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(Timestamp createdOn) {
		this.createdOn = createdOn;
	}

	public String getCreatedBy() {
		return CreatedBy;
	}

	public void setCreatedBy(String createdBy) {
		CreatedBy = createdBy;
	}

}
