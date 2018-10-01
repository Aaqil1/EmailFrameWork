package com.cantor.dataquery.api.dao;

import java.util.List;
import java.util.Map;

public interface CPBDWDAO {

	public Map<String, Object> getClientSubAccount(String underlyingSQL, Map<String, Object> paramsMap);

	public Map<String, Object> getBrokerMapping(String underlyingSQL, Map<String, Object> paramsMap);

	public String getDefaultValue(String defaultValueSQL);

	public List<String> getValueLookup(String valueLookupSQL);

}
