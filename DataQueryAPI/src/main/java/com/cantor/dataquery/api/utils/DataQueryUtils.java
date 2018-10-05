package com.cantor.dataquery.api.utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataQueryUtils {

	public static String replaceParamsInSQL(String underlyingSQL, Map<String, Object> paramsMap) {

		for (String paramName : paramsMap.keySet())
			underlyingSQL = underlyingSQL.replaceAll(":" + paramName, "'" + paramsMap.get(paramName) + "'");
		return underlyingSQL;

	}

	public static boolean validateParams(String viewName, List<String> paramsFromUI) {
		boolean status = true;
		if (viewName.equalsIgnoreCase(AppConstants.DW_CLIENT_SUB_ACCOUNT))
			status = paramsFromUI.contains(AppConstants.PARAM_CLIENT_FUND_NBR);
		else if (viewName.equalsIgnoreCase(AppConstants.DW_BROKER_MAPPING))
			status = paramsFromUI.contains(AppConstants.PARAM_FUND_ACCOUNT);
		else if (viewName.equalsIgnoreCase(AppConstants.P3_POSITION_QUERY))
			status = paramsFromUI.contains(AppConstants.PARAM_FIRM_NBR)
					&& (paramsFromUI.contains(AppConstants.PARAM_ACCOUNT_NBR)
							|| paramsFromUI.contains(AppConstants.PARAM_CUSIP_NUMBER));
		else if (viewName.equalsIgnoreCase(AppConstants.P3_CASH_JOURNALS_QUERY))
			status = paramsFromUI.contains(AppConstants.PARAM_FIRM_NBR)
					&& (paramsFromUI.contains(AppConstants.PARAM_ENTRY_DATE_START)
							&& paramsFromUI.contains(AppConstants.PARAM_ENTRY_DATE_END))
					&& paramsFromUI.contains(AppConstants.PARAM_ACCOUNT_NBR);
		else if (viewName.equalsIgnoreCase(AppConstants.P3_TRADE_QUERY))
			status = paramsFromUI.contains(AppConstants.PARAM_FIRM_NBR)
					&& ((paramsFromUI.contains(AppConstants.PARAM_ENTRY_DATE_START)
							&& paramsFromUI.contains(AppConstants.PARAM_ENTRY_DATE_END))
							|| (paramsFromUI.contains(AppConstants.PARAM_TRADE_DATE_START)
									&& paramsFromUI.contains(AppConstants.PARAM_TRADE_DATE_END)))
					&& (paramsFromUI.contains(AppConstants.PARAM_ACCOUNT_NBR)
							|| paramsFromUI.contains(AppConstants.PARAM_CUSIP_NUMBER));

		return status;
	}

	public static Map<String, Object> covertJsonToMap(String paramsMapJson) throws PortalServiceException {
		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		log.info("Convert paramsMapJson to Object!");
		try {
			paramsMap = objectMapper.readValue(paramsMapJson, new TypeReference<Map<String, Object>>() {
			});
		} catch (JsonParseException jpEx) {
			log.error("JsonParseException occured while converting paramsMapJson to Object !");
			throw new PortalServiceException("JsonParseException occured while converting paramsMapJson to Object !",
					jpEx);

		} catch (JsonMappingException jmEx) {
			log.error("JsonMappingException occured while converting paramsMapJson to Object !");
			throw new PortalServiceException("JsonMappingException occured while converting paramsMapJson to Object !",
					jmEx);

		} catch (IOException ioEx) {
			log.error("IOException occured while converting paramsMapJson to Object !");
			throw new PortalServiceException("IOException occured while converting paramsMapJson to Object !", ioEx);
		}

		log.info("Successfully converted paramsMapJson to Object");
		return paramsMap;
	}

}
