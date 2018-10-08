package com.cantor.dataquery.api.dao.domain;

import java.sql.Timestamp;

import javax.persistence.Column;

public class Params {
	@Column(name = "VIEW_ID")
	private int viewId;
	@Column(name = "PARAM_LABEL")
	private String paramLabel;
	@Column(name = "PARAM_NAME")
	private String paramName;
	@Column(name = "PARAM_TYPE")
	private String paramType;
	@Column(name = "IS_MANDATORY")
	private String isMandatory;
	@Column(name = "DEFAULT_VALUE_SQL")
	private String defaultValueSQL;
	@Column(name = "VALUE_LOOKUP_SQL")
	private String valueLookUpSQL;
	@Column(name = "UNDERLYING_SQL_FILTER")
	private String underlyingSQLFilter;
	@Column(name = "CREATED_ON")
	private Timestamp createdOn;
	@Column(name = "CREATED_BY")
	private String createdBy;

	public Params() {
		super();
	}

	public Params(int viewId, String paramLabel, String paramName, String paramType, String isMandatory,
			String defaultValueSQL, String valueLookUpSQL, String underlyingSQLFilter, Timestamp createdOn,
			String createdBy) {
		super();
		this.viewId = viewId;
		this.paramLabel = paramLabel;
		this.paramName = paramName;
		this.paramType = paramType;
		this.isMandatory = isMandatory;
		this.defaultValueSQL = defaultValueSQL;
		this.valueLookUpSQL = valueLookUpSQL;
		this.underlyingSQLFilter = underlyingSQLFilter;
		this.createdOn = createdOn;
		this.createdBy = createdBy;
	}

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
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

}
