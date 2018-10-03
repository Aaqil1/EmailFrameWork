package com.cantor.dataquery.api.dao.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.dao.P3SybaseDAO;
import com.cantor.dataquery.api.dao.mapper.P3CashJournalsRSExtractor;
import com.cantor.dataquery.api.dao.mapper.P3PositionRSExtractor;
import com.cantor.dataquery.api.dao.mapper.T0PositionsInPrimeRSExtractor;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("p3SybaseDAO")
@Slf4j
public class P3SybaseDAOImpl implements P3SybaseDAO {

	@Autowired
	@Qualifier("jdbcTemplateP3Sybase")
	protected JdbcTemplate jdbcTemplateP3Sybase;

	@Override
	public Map<String, Object> getP3Position(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> p3PositionMap = new LinkedHashMap<String, Object>();
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.debug("Exceuting : {} -DAO Call!", queryToExecute);
			p3PositionMap = jdbcTemplateP3Sybase.query(queryToExecute, new P3PositionRSExtractor());
			log.debug("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for P3 Position Query ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching data for P3 Position Query !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for P3 Position Query ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for P3 Position Query !", ex);

		}
		return p3PositionMap;

	}

	@Override
	public Map<String, Object> getP3CashJournals(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> p3CashJournalsMap = new LinkedHashMap<String, Object>();
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.debug("Exceuting : {} -DAO Call!", queryToExecute);
			p3CashJournalsMap = jdbcTemplateP3Sybase.query(queryToExecute, new P3CashJournalsRSExtractor());
			log.debug("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for P3 Cash Journals ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching data for P3 Cash Journals !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for P3 Cash Journals ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for P3 Cash Journals !", ex);

		}
		return p3CashJournalsMap;

	}

	@Override
	public Map<String, Object> getT0PositionsInPrime(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> t0PositionsInPrimeMap = new LinkedHashMap<String, Object>();
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.debug("Exceuting : {} -DAO Call!", queryToExecute);
			t0PositionsInPrimeMap = jdbcTemplateP3Sybase.query(queryToExecute, new T0PositionsInPrimeRSExtractor());
			log.debug("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for T-0 Positions in Prime ! "
					+ daEx.getMessage());
			throw new PortalDataException(
					"DataAccessException occurred while fetching data for T-0 Positions in Prime !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for T-0 Positions in Prime ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for T-0 Positions in Prime !", ex);

		}
		return t0PositionsInPrimeMap;

	}

}
