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

import com.cantor.dataquery.api.dao.domain.SubAccount;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubAccountRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {

		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] subAccountFields = SubAccount.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));

			if (Modifier.isPrivate(subAccountFields[i - 1].getModifiers())) {
				subAccountFields[i - 1].setAccessible(true);
				sqlMetaData.setField(subAccountFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<SubAccount> subAccountList = new ArrayList<SubAccount>();
		while (resultSet.next()) {
			SubAccount subAccount = new SubAccount();
			subAccount.setName(resultSet.getString("NAME"));
			subAccount.setAcctNbr(resultSet.getString("ACCT_NBR"));
			subAccount.setGsecClientNbr(resultSet.getString("GSEC_CLIENT_NBR"));
			subAccount.setShortName(resultSet.getString("SHORT_NAME"));
			subAccount.setSbsMargin(resultSet.getString("SBS_MARGIN"));
			subAccount.setDvp(resultSet.getString("DVP"));
			subAccount.setDateOpened(resultSet.getDate("DATE_OPENED"));
			subAccount.setDateClosed(resultSet.getDate("DATE_CLOSED"));
			subAccountList.add(subAccount);

		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", subAccountList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", subAccountList.size());
		return mp;
	}

}
