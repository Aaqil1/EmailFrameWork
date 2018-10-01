package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;

public interface PortalDAO {

	public List<View> getAllViewsList();

	public View getViewsObject(String viewName);

	public List<Params> getAllParamsList();

	public List<Params> getParamsList(String viewName);

	public List<UserPreference> getUserPreferences(String userId);

	public void saveUserPreferences(String userId, int viewId, Map<String, Object> paramsMap);

}
