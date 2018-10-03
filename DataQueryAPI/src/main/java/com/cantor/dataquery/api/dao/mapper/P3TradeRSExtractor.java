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

import com.cantor.dataquery.api.dao.domain.P3Trade;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class P3TradeRSExtractor implements ResultSetExtractor<Map<String, Object>> {

	@Override
	public Map<String, Object> extractData(ResultSet resultSet) throws SQLException, DataAccessException {
		Map<String, Object> mp = new LinkedHashMap<String, Object>();

		List<SQLMetaData> metadataList = new ArrayList<SQLMetaData>();
		ResultSetMetaData rsmd = resultSet.getMetaData();
		int columnCount = rsmd.getColumnCount();
		Field[] p3TradeFields = P3Trade.class.getDeclaredFields();
		SQLMetaData sqlMetaData;
		for (int i = 1; i <= columnCount; i++) {
			sqlMetaData = new SQLMetaData();
			sqlMetaData.setHeaderName(rsmd.getColumnName(i));
			if (Modifier.isPrivate(p3TradeFields[i - 1].getModifiers())) {
				p3TradeFields[i - 1].setAccessible(true);
				sqlMetaData.setField(p3TradeFields[i - 1].getName());
			}
			metadataList.add(sqlMetaData);
		}

		List<P3Trade> p3TradeList = new ArrayList<P3Trade>();
		while (resultSet.next()) {
			P3Trade p3Trade = new P3Trade();
			p3Trade.setCancel(resultSet.getString("Cancel"));
			p3Trade.setAccountNbr(resultSet.getString("Acct"));
			p3Trade.setCusipNumber(resultSet.getString("Cusip"));
			p3Trade.setBuySell(resultSet.getString("B/S"));
			p3Trade.setMarket(resultSet.getString("Mkt"));
			p3Trade.setTradeNbr(resultSet.getString("Trd #"));
			p3Trade.setTradeDate(resultSet.getString("Trd Dt"));
			p3Trade.setSettleDate(resultSet.getString("Stl Dt"));
			p3Trade.setEntryDate(resultSet.getString("Entry Dt"));
			p3Trade.setQuantity(resultSet.getString("Qty"));
			p3Trade.setPrincipalAmt(resultSet.getString("Principal"));
			p3Trade.setTradeInterest(resultSet.getString("Interest"));
			p3Trade.setNetAmount(resultSet.getString("Net"));
			p3Trade.setPrice(resultSet.getString("Price"));
			p3Trade.setFactor(resultSet.getString("Factor"));
			p3Trade.setCouponYield(resultSet.getString("Coupon Yield"));
			p3Trade.setFactorDate(resultSet.getString("Factor Dt"));
			p3Trade.setTrailer(resultSet.getString("Trailer"));
			p3Trade.setOrigTradeNbr(resultSet.getString("Orig Trade Nbr"));
			p3Trade.setContra(resultSet.getString("Contra"));
			p3Trade.setFrontAccount(resultSet.getString("Front Acct"));
			p3Trade.setUderId(resultSet.getString("UserID"));
			p3Trade.setEnteredBy(resultSet.getString("Entered By"));
			p3Trade.setRr(resultSet.getString("RR"));
			p3Trade.setCurrency(resultSet.getString("CCY"));
			p3TradeList.add(p3Trade);
		}
		mp.put("columnDefs", metadataList);
		mp.put("rowData", p3TradeList);
		log.debug("extractData() Size of the resultSet is {} -DAO Call!", p3TradeList.size());
		return mp;

	}

}
