package com.cantor.dataquery.api.dao.impl;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.DataQueryDAO;
import com.cantor.dataquery.api.dao.domain.BrokerMapping;
import com.cantor.dataquery.api.dao.domain.CPBBillingClientDetail;
import com.cantor.dataquery.api.dao.domain.P3CashJournals;
import com.cantor.dataquery.api.dao.domain.P3Position;
import com.cantor.dataquery.api.dao.domain.P3Trade;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.SubAccount;
import com.cantor.dataquery.api.dao.domain.T0PositionsInPrime;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.ColumnRowMapper;
import com.cantor.dataquery.api.utils.DataQueryUtils;
import com.cantor.dataquery.api.vo.SQLMetaData;

import lombok.extern.slf4j.Slf4j;

@Repository("dataQueryDAO")
@Slf4j
public class DataQueryDAOImpl implements DataQueryDAO {

	@Autowired
	@Qualifier("jdbcTemplateCPBDW")
	protected JdbcTemplate jdbcTemplateCPBDW;

	@Autowired
	@Qualifier("jdbcTemplateP3Sybase")
	protected JdbcTemplate jdbcTemplateP3Sybase;

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public Map<String, Object> getGridData(String viewName, String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		String queryToExecute = null;
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		List<SQLMetaData> columnDefs = new ArrayList<SQLMetaData>();
		List<Object> rowData = new ArrayList<Object>();
		log.info("Fetch Grid Data for the View : {} -DAO Call!", viewName);
		try {
			queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.info("Execute SQL : {} -DAO Call!", queryToExecute);

			if (viewName.equalsIgnoreCase(AppConstants.DW_CLIENT_SUB_ACCOUNT)) {
				columnDefs = DataQueryUtils.getColumnDefs(SubAccount.class);
				rowData = jdbcTemplateCPBDW.query(queryToExecute, new ColumnRowMapper(SubAccount.class, true));
			} else if (viewName.equalsIgnoreCase(AppConstants.DW_BROKER_MAPPING)) {
				columnDefs = DataQueryUtils.getColumnDefs(BrokerMapping.class);
				rowData = jdbcTemplateCPBDW.query(queryToExecute, new ColumnRowMapper(BrokerMapping.class, true));
			} else if (viewName.equalsIgnoreCase(AppConstants.P3_POSITION_QUERY)) {
				columnDefs = DataQueryUtils.getColumnDefs(P3Position.class);
				rowData = jdbcTemplateP3Sybase.query(queryToExecute, new ColumnRowMapper(P3Position.class, true));
			} else if (viewName.equalsIgnoreCase(AppConstants.P3_CASH_JOURNALS_QUERY)) {
				columnDefs = DataQueryUtils.getColumnDefs(P3CashJournals.class);
				rowData = jdbcTemplateP3Sybase.query(queryToExecute, new ColumnRowMapper(P3CashJournals.class, true));
			} else if (viewName.equalsIgnoreCase(AppConstants.T0_POSITIONS_IN_PRIME)) {
				columnDefs = DataQueryUtils.getColumnDefs(T0PositionsInPrime.class);
				rowData = jdbcTemplateP3Sybase.query(queryToExecute,
						new ColumnRowMapper(T0PositionsInPrime.class, true));
			} else if (viewName.equalsIgnoreCase(AppConstants.CLIENT_NON_FINANCING_FEES)) {
				columnDefs = DataQueryUtils.getColumnDefs(CPBBillingClientDetail.class);
				rowData = jdbcTemplateCPBDW.query(queryToExecute,
						new ColumnRowMapper(CPBBillingClientDetail.class, true));
			}
			log.info("Successfully fetched Grid Data for the View : {} -DAO Call!", viewName);
			log.info("{} -Size of the resultSet is {} -DAO Call!", viewName, rowData.size());
			resultMap.put(AppConstants.COLUMN_DEFS, columnDefs);
			resultMap.put(AppConstants.ROW_DATA, rowData);
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for {} ! " + daEx.getMessage(), viewName);
			throw new PortalDataException("DataAccessException occurred while fetching data for " + viewName + " !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for {} ! " + ex.getMessage(), viewName);
			throw new PortalDataException("Exception occurred while fetching data for " + viewName + " !", ex);

		}

		return resultMap;
	}

	@Override
	public Map<String, Object> getP3Trade(View viewObject, List<Params> paramsList, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		List<SQLMetaData> columnDefs = new ArrayList<SQLMetaData>();
		List<P3Trade> rowData = new ArrayList<P3Trade>();

		SingleConnectionDataSource scds = null;
		try {
			scds = new SingleConnectionDataSource(jdbcTemplateP3Sybase.getDataSource().getConnection(), true);
		} catch (SQLException sqlEx) {
			throw new PortalDataException("Unable to create single connection ds", sqlEx);
		}

		try {
			JdbcTemplate jdbcTemplateP3SybaseSC = new JdbcTemplate(scds);
			jdbcTemplateP3SybaseSC.setMaxRows(AppConstants.JDBC_TEMPLATE_MAX_ROWS);
			jdbcTemplateP3SybaseSC.setQueryTimeout(AppConstants.JDBC_TEMPLATE_QUERY_TIMEOUT);

			String underlyingSQL = viewObject.getUnderlyingSQL();
			String processSQL1 = AppConstants.P3_TRADE_SQL1;
			String processSQL2 = AppConstants.P3_TRADE_SQL2;
			String processSQL3 = AppConstants.P3_TRADE_SQL3;
			String processSQL4 = AppConstants.P3_TRADE_SQL4;
			String processSQL5 = AppConstants.P3_TRADE_SQL5;
			List<String> listOfParams = new ArrayList<String>(paramsMap.keySet());

			for (Params params : paramsList) {
				if (listOfParams.contains(params.getParamName())) {
					processSQL1 = processSQL1 + " " + params.getUnderlyingSQLFilter();
					processSQL2 = processSQL2 + " " + params.getUnderlyingSQLFilter();
				}
			}

			processSQL1 = DataQueryUtils.replaceParamsInSQL(processSQL1, paramsMap);
			processSQL2 = DataQueryUtils.replaceParamsInSQL(processSQL2, paramsMap);

			log.info("Exceuting : {} -DAO Call!", processSQL1);
			jdbcTemplateP3SybaseSC.execute(processSQL1);
			log.info("Successfully executed SQL -DAO Call!");

			log.info("Exceuting : {} -DAO Call!", processSQL2);
			jdbcTemplateP3SybaseSC.execute(processSQL2);
			log.info("Successfully executed SQL -DAO Call!");

			log.info("Exceuting : {} -DAO Call!", processSQL3);
			jdbcTemplateP3SybaseSC.execute(processSQL3);
			log.info("Successfully executed SQL -DAO Call!");

			log.info("Exceuting : {} -DAO Call!", underlyingSQL);
			columnDefs = DataQueryUtils.getColumnDefs(P3Trade.class);
			rowData = jdbcTemplateP3SybaseSC.query(underlyingSQL, new ColumnRowMapper<P3Trade>(P3Trade.class, true));
			log.info("Successfully executed SQL -DAO Call!");			
			resultMap.put(AppConstants.COLUMN_DEFS, columnDefs);
			resultMap.put(AppConstants.ROW_DATA, rowData);

			log.info("Exceuting : {} -DAO Call!", processSQL4);
			jdbcTemplateP3SybaseSC.update(processSQL4);
			log.info("Successfully executed SQL -DAO Call!");

			log.info("Exceuting : {} -DAO Call!", processSQL5);
			jdbcTemplateP3SybaseSC.update(processSQL5);
			log.info("Successfully executed SQL -DAO Call!");
			
			log.info("{} -Size of the resultSet is {} -DAO Call!", viewObject.getViewName(), rowData.size());
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for P3 Trade Query ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching data for P3 Trade Query !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for P3 Trade Query ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for P3 Trade Query !", ex);

		} finally {
			scds.destroy();
			// log.info("Successfully destroyed SingleConnectionDataSource -DAO Call!");
		}
		return resultMap;

	}

}
