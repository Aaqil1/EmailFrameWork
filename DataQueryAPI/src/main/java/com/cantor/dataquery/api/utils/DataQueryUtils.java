package com.cantor.dataquery.api.utils;

import java.util.Map;

public class DataQueryUtils {

	public static String replaceParamsInSQL(String underlyingSQL, Map<String, Object> paramsMap) {

		for (String paramName : paramsMap.keySet())
			underlyingSQL = underlyingSQL.replaceAll(":" + paramName, "'" + paramsMap.get(paramName) + "'");
		return underlyingSQL;

	}

}
