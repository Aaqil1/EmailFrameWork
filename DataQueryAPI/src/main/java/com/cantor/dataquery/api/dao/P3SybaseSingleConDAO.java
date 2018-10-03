package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;

public interface P3SybaseSingleConDAO {

	public Map<String, Object> getP3Trade(View viewObject, List<Params> paramsList, Map<String, Object> paramsMap)
			throws PortalDataException;

}
