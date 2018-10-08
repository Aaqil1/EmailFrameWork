package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;

public interface CommonsDAO {

	public List<View> getAllViewsList() throws PortalDataException;

	public View getViewObject(String viewName) throws PortalDataException;

	public List<Params> getAllParamsList() throws PortalDataException;

	public List<Params> getParamsList(String viewName) throws PortalDataException;

	public String getDefaultValue(String defaultValueSQL) throws PortalDataException;

	public List<String> getValueLookup(String valueLookupSQL) throws PortalDataException;

	public List<UserPreference> getUserPreferences(String userId) throws PortalDataException;

	public void saveUserPreferences(String userId, int viewId, Map<String, Object> paramsMap)
			throws PortalDataException;

}
