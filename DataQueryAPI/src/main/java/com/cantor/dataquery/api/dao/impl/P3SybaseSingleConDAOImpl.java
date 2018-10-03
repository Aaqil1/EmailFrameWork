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
import com.cantor.dataquery.api.dao.P3SybaseSingleConDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.dao.mapper.P3TradeRSExtractor;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("p3SybaseSingleConDAO")
@Slf4j
public class P3SybaseSingleConDAOImpl implements P3SybaseSingleConDAO {

	@Autowired
	@Qualifier("jdbcTemplateP3Sybase")
	protected JdbcTemplate jdbcTemplateP3Sybase;

	@Override
	public Map<String, Object> getP3Trade(View viewObject, List<Params> paramsList, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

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

			log.debug("Exceuting : {} -DAO Call!", processSQL1);
			jdbcTemplateP3SybaseSC.execute(processSQL1);
			log.debug("Successfully executed SQL -DAO Call!");

			log.debug("Exceuting : {} -DAO Call!", processSQL2);
			jdbcTemplateP3SybaseSC.execute(processSQL2);
			log.debug("Successfully executed SQL -DAO Call!");

			log.debug("Exceuting : {} -DAO Call!", processSQL3);
			jdbcTemplateP3SybaseSC.execute(processSQL3);
			log.debug("Successfully executed SQL -DAO Call!");

			log.debug("Exceuting : {} -DAO Call!", underlyingSQL);
			resultMap = jdbcTemplateP3SybaseSC.query(underlyingSQL, new P3TradeRSExtractor());
			log.debug("Successfully executed SQL -DAO Call!");

			log.debug("Exceuting : {} -DAO Call!", processSQL4);
			jdbcTemplateP3SybaseSC.update(processSQL4);
			log.debug("Successfully executed SQL -DAO Call!");

			log.debug("Exceuting : {} -DAO Call!", processSQL5);
			jdbcTemplateP3SybaseSC.update(processSQL5);
			log.debug("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for P3 Trade Query ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching data for P3 Trade Query !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for P3 Trade Query ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for P3 Trade Query !", ex);

		} finally {
			scds.destroy();
			log.debug("Successfully destroyed SingleConnectionDataSource -DAO Call!");
		}
		return resultMap;

	}

}
