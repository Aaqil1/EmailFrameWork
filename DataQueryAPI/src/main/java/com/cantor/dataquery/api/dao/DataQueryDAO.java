package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;

public interface DataQueryDAO {

	public Map<String, Object> getGridData(String viewName, String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException;

	Map<String, Object> getP3Trade(View viewObject, List<Params> paramsList, Map<String, Object> paramsMap)
			throws PortalDataException;

}
