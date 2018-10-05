package com.cantor.dataquery.api.dao.domain;

import javax.persistence.Column;

public class UserPreference {

	@Column(name = "VIEW_NAME")
	private String viewName;
	@Column(name = "PARAM_NAME")
	private String paramName;
	@Column(name = "PARAM_VALUE")
	private String paramValue;

	public UserPreference() {
		super();
	}

	public UserPreference(String viewName, String paramName, String paramValue) {
		super();
		this.viewName = viewName;
		this.paramName = paramName;
		this.paramValue = paramValue;
	}

	public String getViewName() {
		return viewName;
	}

	public void setViewName(String viewName) {
		this.viewName = viewName;
	}

	public String getParamName() {
		return paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public String getParamValue() {
		return paramValue;
	}

	public void setParamValue(String paramValue) {
		this.paramValue = paramValue;
	}

}
