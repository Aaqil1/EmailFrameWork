package com.cantor.dataquery.api.dao;

import java.util.Map;

import com.cantor.dataquery.api.exception.PortalDataException;

public interface DataQueryDAO {

	public Map<String, Object> getGridData(String viewName, String queryToExecute) throws PortalDataException;

	Map<String, Object> getP3Trade(String viewName, String queryToExecute, String processSQL1, String processSQL2)
			throws PortalDataException;

}
