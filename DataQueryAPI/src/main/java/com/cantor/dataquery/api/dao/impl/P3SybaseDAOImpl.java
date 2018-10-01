package com.cantor.dataquery.api.dao.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.dao.P3SybaseDAO;
import com.cantor.dataquery.api.dao.mapper.P3CashJournalsRSExtractor;
import com.cantor.dataquery.api.dao.mapper.P3PositionRSExtractor;
import com.cantor.dataquery.api.dao.mapper.T0PositionsInPrimeRSExtractor;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("p3SybaseDAO")
@Slf4j
public class P3SybaseDAOImpl implements P3SybaseDAO {

	@Autowired
	@Qualifier("jdbcTemplateP3Sybase")
	protected JdbcTemplate jdbcTemplateP3Sybase;

	@Override
	public Map<String, Object> getP3Position(String underlyingSQL, Map<String, Object> paramsMap) {
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
		log.debug("getP3Position() Exceuting : {} -DAO Call!", queryToExecute);		
		Map<String, Object> p3PositionList = jdbcTemplateP3Sybase.query(queryToExecute, new P3PositionRSExtractor());
		log.debug("getP3Position() Successfully executed SQL -DAO Call!");
		return p3PositionList;

	}

	@Override
	public Map<String, Object> getP3CashJournals(String underlyingSQL, Map<String, Object> paramsMap) {
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
		log.debug("getP3CashJournals() Exceuting : {} -DAO Call!", queryToExecute);		
		Map<String, Object> p3CashJournalsList = jdbcTemplateP3Sybase.query(queryToExecute,
				new P3CashJournalsRSExtractor());
		log.debug("getP3CashJournals() Successfully executed SQL -DAO Call!");
		return p3CashJournalsList;

	}

	@Override
	public Map<String, Object> getT0PositionsInPrime(String underlyingSQL, Map<String, Object> paramsMap) {
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
		log.debug("getT0PositionsInPrime() Exceuting : {} -DAO Call!", queryToExecute);		
		Map<String, Object> t0PositionsInPrimeList = jdbcTemplateP3Sybase.query(queryToExecute,
				new T0PositionsInPrimeRSExtractor());
		log.debug("getT0PositionsInPrime() Successfully executed SQL -DAO Call!");
		return t0PositionsInPrimeList;

	}

}
