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

import com.cantor.dataquery.api.dao.domain.P3Position;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class P3PositionRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {

		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] p3PositionFields = P3Position.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));

			if (Modifier.isPrivate(p3PositionFields[i - 1].getModifiers())) {
				p3PositionFields[i - 1].setAccessible(true);
				sqlMetaData.setField(p3PositionFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<P3Position> p3PositionList = new ArrayList<P3Position>();
		while (resultSet.next()) {
			P3Position p3Position = new P3Position();
			p3Position.setAccountNumber(resultSet.getString("ACCT_NBR"));
			p3Position.setCusipNumber(resultSet.getString("CUSIP_NUMBER"));
			p3Position.setAccountType(resultSet.getString("ACCT_TYPE"));
			p3Position.setTradeDateQuantity(resultSet.getString("TradeDateQuantity"));
			p3Position.setSettleDateQuantity(resultSet.getString("SettleDateQuantity"));
			p3Position.setCurrency(resultSet.getString("Currency"));
			p3PositionList.add(p3Position);
		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", p3PositionList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", p3PositionList.size());
		return mp;
	}

}
