package com.cantor.dataquery.api.service;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;

public interface DataQueryService {
	
	public List<ViewParamDetailsMap> getViewParamDetailsMap();

	public Map<String, Object> getGridData(String viewName, Map<String, Object> paramsMap);

	public Map<String, Object> getTradeData(String viewName, Map<String, Object> paramsMap);
	
	public Map<String,List<UserPreference>> getUserPreferences(String userId);

	public void saveUserPreferences(String userId, String viewName, Map<String, Object> paramsMap);

}
