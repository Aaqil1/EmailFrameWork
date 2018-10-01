package com.cantor.dataquery.api.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.dao.CPBDWDAO;
import com.cantor.dataquery.api.dao.mapper.BrokerMappingRSExtractor;
import com.cantor.dataquery.api.dao.mapper.SubAccountRSExtractor;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("cpbdwDAO")
@Slf4j
public class CPBDWDAOImpl implements CPBDWDAO {

	@Autowired
	@Qualifier("jdbcTemplateCPBDW")
	protected JdbcTemplate jdbcTemplateCPBDW;

	@Override
	public Map<String, Object> getClientSubAccount(String underlyingSQL, Map<String, Object> paramsMap) {
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
		log.debug("getClientSubAccount() Exceuting : {} -DAO Call!", queryToExecute);		
		Map<String, Object> subAccountList = jdbcTemplateCPBDW.query(queryToExecute, new SubAccountRSExtractor());
		log.debug("getClientSubAccount() Successfully executed SQL -DAO Call!");
		return subAccountList;

	}

	@Override
	public Map<String, Object> getBrokerMapping(String underlyingSQL, Map<String, Object> paramsMap) {
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
		log.debug("getBrokerMapping() Exceuting : {} -DAO Call!", queryToExecute);		
		Map<String, Object> brokerMappingList = jdbcTemplateCPBDW.query(queryToExecute, new BrokerMappingRSExtractor());
		log.debug("getBrokerMapping() Successfully executed SQL -DAO Call!");
		return brokerMappingList;

	}

	@Override
	public String getDefaultValue(String defaultValueSQL) {
		log.debug("getDefaultValue() Execute defaultValueSQL : {} -DAO Call!", defaultValueSQL);
		List<String> defaultValues = new ArrayList<String>();
		if (defaultValueSQL != null && !defaultValueSQL.isEmpty()) {
			defaultValues = jdbcTemplateCPBDW.queryForList(defaultValueSQL, String.class);
		}
		log.debug("getDefaultValue() Successfully executed SQL -DAO Call!", defaultValueSQL);

		if (defaultValues != null && !defaultValues.isEmpty()) {
			return defaultValues.get(0);
		} else {
			return "";
		}

	}

	@Override
	public List<String> getValueLookup(String valueLookupSQL) {
		List<String> valueLookUp = new ArrayList<String>();
		if (valueLookupSQL != null && !valueLookupSQL.isEmpty()) {
			log.debug("getValueLookup() Execute valueLookupSQL : {} -DAO Call!", valueLookupSQL);
			valueLookUp = jdbcTemplateCPBDW.queryForList(valueLookupSQL, String.class);
			log.debug("getValueLookup() Successfully executed SQL -DAO Call!", valueLookupSQL);
		}

		return valueLookUp;

	}

}
