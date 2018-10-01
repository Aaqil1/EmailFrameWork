package com.cantor.dataquery.api.dao;

import java.util.Map;

public interface P3SybaseDAO {

	public Map<String, Object> getP3Position(String underlyingSQL, Map<String, Object> paramsMap);

	public Map<String, Object> getP3CashJournals(String underlyingSQL, Map<String, Object> paramsMap);

	public Map<String, Object> getT0PositionsInPrime(String underlyingSQL, Map<String, Object> paramsMap);

}
