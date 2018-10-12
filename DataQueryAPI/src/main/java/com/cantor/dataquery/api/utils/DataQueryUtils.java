package com.cantor.dataquery.api.utils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.joda.time.format.DateTimeFormatterBuilder;
import org.joda.time.format.DateTimeParser;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.cantor.dataquery.api.vo.SQLMetaData;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataQueryUtils {

	public static final DecimalFormat decimalFormat = new DecimalFormat(AppConstants.DECIMAL_FORMAT);

	public static Map<String, Object> covertJsonToMap(String paramsMapJson) throws PortalServiceException {
		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		log.info("Convert paramsMapJson to Object!");
		try {
			paramsMap = objectMapper.readValue(paramsMapJson, new TypeReference<Map<String, Object>>() {
			});
			paramsMap.values().removeAll(Collections.singleton("")); // remove params with no value
			paramsMap.values().removeAll(Collections.singleton(null)); // remove params with null value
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

	public static final Map<String, String> validationMessages = new HashMap<String, String>() {
		/**
		 * 
		 */
		private static final long serialVersionUID = 2836323770471237858L;

		{
			put(AppConstants.DW_CLIENT_SUB_ACCOUNT, AppConstants.DW_CLIENT_SUB_ACCOUNT_MSG);
			put(AppConstants.DW_BROKER_MAPPING, AppConstants.DW_BROKER_MAPPING_MSG);
			put(AppConstants.P3_POSITION_QUERY, AppConstants.P3_POSITION_QUERY_MSG);
			put(AppConstants.P3_CASH_JOURNALS_QUERY, AppConstants.P3_CASH_JOURNALS_QUERY_MSG);
			put(AppConstants.P3_TRADE_QUERY, AppConstants.P3_TRADE_QUERY_MSG);
			put(AppConstants.CLIENT_NON_FINANCING_FEES, AppConstants.CLIENT_NON_FINANCING_FEES_MSG);
		}

	};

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
		else if (viewName.equalsIgnoreCase(AppConstants.CLIENT_NON_FINANCING_FEES))
			status = paramsFromUI.contains(AppConstants.PARAM_ACCOUNT_NBR)
					&& paramsFromUI.contains(AppConstants.PARAM_CUR_BIZ_DATE);

		return status;
	}

	public static final List<String> dateFields = new ArrayList<String>() {
		/**
		* 
		*/
		private static final long serialVersionUID = -148427372427009089L;

		{
			add(AppConstants.PARAM_ENTRY_DATE_START);
			add(AppConstants.PARAM_ENTRY_DATE_END);
			add(AppConstants.PARAM_TRADE_DATE_START);
			add(AppConstants.PARAM_TRADE_DATE_END);
			add(AppConstants.PARAM_CUR_BIZ_DATE);
		}
	};

	public static String getFormattedInput(String paramName, String paramValue) {
		String formattedParmValue = paramValue;

		if (AppConstants.ENABLE_INPUT_FORMATTING) {

			if (dateFields.contains(paramName)) {
				try {
					DateTimeParser[] dateParsers = { DateTimeFormat.forPattern("MM/dd/yyyy").getParser(),
							DateTimeFormat.forPattern("yyyy-MM-dd").getParser(),
							DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").getParser() };
					DateTimeFormatter formatter = new DateTimeFormatterBuilder().append(null, dateParsers)
							.toFormatter();
					DateTime inputDateTime = formatter.parseDateTime(paramValue);
					formattedParmValue = new SimpleDateFormat(AppConstants.INPUT_DATE_FORMAT)
							.format(inputDateTime.toDate());
				} catch (Exception ex) {
					formattedParmValue = paramValue;
				}
			} else {
				formattedParmValue = paramValue;
			}

		} else {
			formattedParmValue = paramValue;
		}
		return formattedParmValue;
	}

	public static String buildQuery(String underlyingSQL, List<Params> paramsList, Map<String, Object> paramsMap) {
		List<String> paramsFromUI = new ArrayList<String>(paramsMap.keySet());
		String paramName;
		String paramValue;
		String paramNamePlaceHolder;
		String formattedParamValue;
		for (Params params : paramsList) {
			paramName = params.getParamName();
			if (paramsFromUI.contains(paramName)) {
				paramNamePlaceHolder = ":".concat(paramName);
				paramValue = paramsMap.get(paramName).toString();
				formattedParamValue = getFormattedInput(paramName, paramValue);
				underlyingSQL = underlyingSQL.concat(" ").concat(params.getUnderlyingSQLFilter());
				underlyingSQL = underlyingSQL.replaceAll(paramNamePlaceHolder,
						"'".concat(formattedParamValue).concat("'"));
			}
		}

		return underlyingSQL;

	}

	public static String replaceParamsInSQL(String underlyingSQL, Map<String, Object> paramsMap) {

		for (String paramName : paramsMap.keySet())
			underlyingSQL = underlyingSQL.replaceAll(":".concat(paramName), "'".concat(paramsMap.get(paramName).toString()).concat("'"));
		return underlyingSQL;

	}

	public static List<SQLMetaData> getColumnDefs(Class<?> domain) {

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		Field[] domainFields = domain.getDeclaredFields();
		SQLMetaData sqlMetaData;

		for (Field field : domainFields) {
			field.setAccessible(true);
			Column column = field.getAnnotation(Column.class);
			String columnName = column.name();

			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(columnName);
			sqlMetaData.setField(field.getName());
			metadataList.add(sqlMetaData);

		}

		return metadataList;
	}

	public static String getFormattedNumber(String input) {
		if (AppConstants.ENABLE_DECIMAL_FORMAT) {
			try {
				return decimalFormat.format(Double.valueOf(input));
			} catch (NumberFormatException nfEx) {
				return input;
			} catch (Exception ex) {
				return input;
			}
		} else {
			return input;
		}
	}

}
