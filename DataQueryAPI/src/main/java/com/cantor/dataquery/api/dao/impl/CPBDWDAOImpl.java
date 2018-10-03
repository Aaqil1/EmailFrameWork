package com.cantor.dataquery.api.dao.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.dao.CPBDWDAO;
import com.cantor.dataquery.api.dao.mapper.BrokerMappingRSExtractor;
import com.cantor.dataquery.api.dao.mapper.SubAccountRSExtractor;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("cpbdwDAO")
@Slf4j
public class CPBDWDAOImpl implements CPBDWDAO {

	@Autowired
	@Qualifier("jdbcTemplateCPBDW")
	protected JdbcTemplate jdbcTemplateCPBDW;

	@Override
	public Map<String, Object> getClientSubAccount(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> subAccountMap = new LinkedHashMap<String, Object>();
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.info("Exceuting : {} -DAO Call!", queryToExecute);
			subAccountMap = jdbcTemplateCPBDW.query(queryToExecute, new SubAccountRSExtractor());
			log.info("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error(
					"DataAccessException occurred while fetching data for DW Client Sub Account ! " + daEx.getMessage());
			throw new PortalDataException(
					"DataAccessException occurred while fetching data for DW Client Sub Account !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for DW Client Sub Account ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for DW Client Sub Account !", ex);

		}
		return subAccountMap;
	}

	@Override
	public Map<String, Object> getBrokerMapping(String underlyingSQL, Map<String, Object> paramsMap)
			throws PortalDataException {
		Map<String, Object> brokerMappingMap = new LinkedHashMap<String, Object>();
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(underlyingSQL, paramsMap);
			log.debug("Exceuting : {} -DAO Call!", queryToExecute);
			brokerMappingMap = jdbcTemplateCPBDW.query(queryToExecute, new BrokerMappingRSExtractor());
			log.debug("Successfully executed SQL -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching data for DW Broker Mapping ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching data for DW Broker Mapping !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching data for DW Broker Mapping ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching data for DW Broker Mapping !", ex);

		}
		return brokerMappingMap;

	}

	@Override
	public String getDefaultValue(String defaultValueSQL) throws PortalDataException {
		log.debug("Execute defaultValueSQL : {} -DAO Call!", defaultValueSQL);
		List<String> defaultValues = new ArrayList<String>();
		String defaultValue = "";
		try {
			if (defaultValueSQL != null && !defaultValueSQL.isEmpty()) {
				defaultValues = jdbcTemplateCPBDW.queryForList(defaultValueSQL, String.class);
			}
			log.debug("Successfully executed SQL -DAO Call!", defaultValueSQL);

			if (defaultValues != null && !defaultValues.isEmpty()) {
				defaultValue = defaultValues.get(0);
			}
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while executing defaultValueSQL ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while executing defaultValueSQL !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while executing defaultValueSQL ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while executing defaultValueSQL !", ex);

		}

		return defaultValue;

	}

	@Override
	public List<String> getValueLookup(String valueLookupSQL) throws PortalDataException {
		List<String> valueLookUp = new ArrayList<String>();
		try {
			if (valueLookupSQL != null && !valueLookupSQL.isEmpty()) {
				log.debug("Execute valueLookupSQL : {} -DAO Call!", valueLookupSQL);
				valueLookUp = jdbcTemplateCPBDW.queryForList(valueLookupSQL, String.class);
				log.debug("Successfully executed SQL -DAO Call!", valueLookupSQL);
			}
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while executing valueLookupSQL ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while executing valueLookupSQL !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while executing valueLookupSQL ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while executing valueLookupSQL !", ex);

		}

		return valueLookUp;

	}

}
