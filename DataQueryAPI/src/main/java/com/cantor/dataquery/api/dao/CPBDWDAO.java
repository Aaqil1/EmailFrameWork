package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.exception.PortalDataException;

public interface CPBDWDAO {

	public Map<String, Object> getClientSubAccount(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException;

	public Map<String, Object> getBrokerMapping(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException;

	public String getDefaultValue(String defaultValueSQL) throws PortalDataException;

	public List<String> getValueLookup(String valueLookupSQL) throws PortalDataException;

}
