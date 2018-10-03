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

import com.cantor.dataquery.api.dao.domain.BrokerMapping;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BrokerMappingRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {

		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] brokerMappingFields = BrokerMapping.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));

			if (Modifier.isPrivate(brokerMappingFields[i - 1].getModifiers())) {
				brokerMappingFields[i - 1].setAccessible(true);
				sqlMetaData.setField(brokerMappingFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<BrokerMapping> brokerMappingList = new ArrayList<BrokerMapping>();
		while (resultSet.next()) {
			BrokerMapping brokerMapping = new BrokerMapping();
			brokerMapping.setFundAccount(resultSet.getString("FundAccount"));
			brokerMapping.setName(resultSet.getString("NAME"));
			brokerMapping.setCounterpartyNickname(resultSet.getString("CounterpartyNickname"));
			brokerMapping.setAccountNumber(resultSet.getString("AccountNumber"));
			brokerMapping.setCounterpartyName(resultSet.getString("CounterpartyName"));
			brokerMapping.setDtcCode(resultSet.getString("DTCCode"));
			brokerMapping.setNsccsymbol(resultSet.getString("NSCCSymbol"));
			brokerMapping.setCounterpartyId(resultSet.getInt("CounterpartyId"));
			brokerMapping.setId(resultSet.getInt("ID"));
			brokerMappingList.add(brokerMapping);
		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", brokerMappingList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", brokerMappingList.size());
		return mp;
	}

}
