package com.cantor.dataquery.api.vo;

import java.util.ArrayList;
import java.util.List;

public class ParamDetails {
	private String paramLabel;
	private String paramName;
	private String paramType;
	private String isMandatory;
	private String defaultValue;
	private List<String> valueLookUp = new ArrayList<String>();

	public ParamDetails() {
	}

	public ParamDetails(String paramLabel, String paramName, String paramType, String isMandatory, String defaultValue,
			List<String> valueLookUp) {
		this.paramLabel = paramLabel;
		this.paramName = paramName;
		this.paramType = paramType;
		this.isMandatory = isMandatory;
		this.defaultValue = defaultValue;
		this.valueLookUp = valueLookUp;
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

	public String getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	public List<String> getValueLookUp() {
		return valueLookUp;
	}

	public void setValueLookUp(List<String> valueLookUp) {
		this.valueLookUp = valueLookUp;
	}

}
