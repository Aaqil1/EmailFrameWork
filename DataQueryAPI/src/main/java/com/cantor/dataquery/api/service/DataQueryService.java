package com.cantor.dataquery.api.service;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;

public interface DataQueryService {

	public List<ViewParamDetailsMap> getViewParamDetailsMap() throws PortalServiceException;

	public Map<String, Object> getGridData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException;

	public Map<String, Object> getTradeData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException;

	public Map<String, List<UserPreference>> getUserPreferences(String userId) throws PortalServiceException;

	public void saveUserPreferences(String userId, String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException;

	public Map<String, List<UserPreference>> getUserPreferencesCache(String userId) throws PortalServiceException;

	public void clearUserPreferencesCache(String userId);
}
