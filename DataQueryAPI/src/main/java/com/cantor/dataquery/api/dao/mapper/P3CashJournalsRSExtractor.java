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

import com.cantor.dataquery.api.dao.domain.P3CashJournals;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class P3CashJournalsRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {

		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] p3CashJournalsFields = P3CashJournals.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));

			if (Modifier.isPrivate(p3CashJournalsFields[i - 1].getModifiers())) {
				p3CashJournalsFields[i - 1].setAccessible(true);
				sqlMetaData.setField(p3CashJournalsFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<P3CashJournals> p3CashJournalsList = new ArrayList<P3CashJournals>();
		while (resultSet.next()) {
			P3CashJournals p3CashJournals = new P3CashJournals();
			p3CashJournals.setAccountNbr(resultSet.getString("ACCT_NBR"));
			p3CashJournals.setCurrency(resultSet.getString("CCURRENCY"));
			p3CashJournals.setSourceProgram(resultSet.getString("SOURCE_PROGRAM"));
			p3CashJournals.setDividendCusipNumber(resultSet.getString("DIVIDEND_CUSIP_NUMBER"));
			p3CashJournals.setDescription(resultSet.getString("DESCRIPTION"));
			p3CashJournals.setAmount(resultSet.getString("AMOUNT"));
			p3CashJournals.setAccountType(resultSet.getString("ACCT_TYPE"));
			p3CashJournals.setEntryDate(resultSet.getString("ENTRY_DATE"));
			p3CashJournals.setSeqNbr(resultSet.getString("SEQ_NBR"));
			p3CashJournals.setTradeDate(resultSet.getString("TRADE_DATE"));
			p3CashJournals.setTradeNbr(resultSet.getString("TRADE_NBR"));
			p3CashJournals.setRecType(resultSet.getString("REC_TYPE"));
			p3CashJournals.setEntryType(resultSet.getString("ENTRY_TYPE"));
			p3CashJournals.setUserId(resultSet.getString("USERID"));
			p3CashJournals.setTerminalId(resultSet.getString("TERMINAL_ID"));
			p3CashJournals.setEntDate(resultSet.getString("ENT_DATE"));
			p3CashJournals.setDivtaxType(resultSet.getString("DIVTAX_TYPE"));
			p3CashJournals.setWihtaxInd(resultSet.getString("WIHTAX_IND"));
			p3CashJournals.setMergeEntry(resultSet.getString("MERGE_ENTRY"));
			p3CashJournals.setHoldFlag(resultSet.getString("HOLD_FLAG"));
			p3CashJournalsList.add(p3CashJournals);
		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", p3CashJournalsList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", p3CashJournalsList.size());
		return mp;

	}

}
