package com.cantor.dataquery.api.vo;

import java.util.ArrayList;
import java.util.List;

public class ViewParamDetailsMap {
	private String viewName;
	List<ParamDetails> paramDetails = new ArrayList<ParamDetails>();

	public ViewParamDetailsMap() {
	}

	public ViewParamDetailsMap(String viewName, List<ParamDetails> paramDetails) {
		this.viewName = viewName;
		this.paramDetails = paramDetails;
	}

	public String getViewName() {
		return viewName;
	}

	public void setViewName(String viewName) {
		this.viewName = viewName;
	}

	public List<ParamDetails> getParamDetails() {
		return paramDetails;
	}

	public void setParamDetails(List<ParamDetails> paramDetails) {
		this.paramDetails = paramDetails;
	}

}
