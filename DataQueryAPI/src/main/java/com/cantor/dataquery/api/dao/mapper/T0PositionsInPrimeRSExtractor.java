package com.cantor.dataquery.api.dao.mapper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.cantor.dataquery.api.dao.domain.T0PositionsInPrime;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class T0PositionsInPrimeRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {

		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] t0PositionsInPrimeFields = T0PositionsInPrime.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));

			if (Modifier.isPrivate(t0PositionsInPrimeFields[i - 1].getModifiers())) {
				t0PositionsInPrimeFields[i - 1].setAccessible(true);
				sqlMetaData.setField(t0PositionsInPrimeFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<T0PositionsInPrime> t0PositionsInPrimeList = new ArrayList<T0PositionsInPrime>();
		while (resultSet.next()) {
			T0PositionsInPrime t0PositionsInPrime = new T0PositionsInPrime();
			t0PositionsInPrime.setAccountNumber(resultSet.getString("ACCT_NBR"));
			t0PositionsInPrime.setCusipNumber(resultSet.getString("CUSIP_NUMBER"));
			t0PositionsInPrime.setAccountTypeName(resultSet.getString("ACCT_TYPE_NAME"));
			t0PositionsInPrime.setTradeQuantity(resultSet.getString("TRADE_QUANTITY"));
			t0PositionsInPrimeList.add(t0PositionsInPrime);
		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", t0PositionsInPrimeList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", t0PositionsInPrimeList.size());
		return mp;
	}

}
