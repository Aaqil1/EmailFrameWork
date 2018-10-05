package com.cantor.dataquery.api.dao.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.CommonsDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.ColumnRowMapper;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("commonsDAO")
@Slf4j
public class CommonsDAOImpl implements CommonsDAO {

	@Autowired
	@Qualifier("jdbcTemplatePortal")
	protected JdbcTemplate jdbcTemplatePortal;

	@Autowired
	@Qualifier("jdbcTemplateCPBDW")
	protected JdbcTemplate jdbcTemplateCPBDW;

	@Override
	public List<View> getAllViewsList() throws PortalDataException {
		List<View> viewList = new ArrayList<View>();
		log.info("Get View Table Info -DAO Call!");
		try {
			viewList = jdbcTemplatePortal.query(AppConstants.AllViewsSQL, new ColumnRowMapper<View>(View.class, true));
			log.info("Successfully completed Get Views Table Info -DAO Call!");

		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching View Table Info ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching View Table Info !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching Views Table Info ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching Views Table Info !", ex);

		}

		return viewList;

	}

	@Override
	public View getViewObject(String viewName) throws PortalDataException {
		View view = null;
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("viewName", viewName);
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.ViewsSQL, paramsMap);
			log.info("Get View Object for the View : {} -DAO Call!", viewName);

			view = jdbcTemplatePortal.queryForObject(queryToExecute, new ColumnRowMapper<View>(View.class, true));
			log.info("Successfully completed Get View Object for the View : {} -DAO Call!", viewName);
		} catch (DataAccessException daEx) {
			log.error(
					"DataAccessException occurred while fetching View Object for the View : {} ! " + daEx.getMessage(),
					viewName);
			throw new PortalDataException(
					"DataAccessException occurred while fetching View Object for the View : " + viewName + " !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching View Object for the View : {} ! " + ex.getMessage(), viewName);
			throw new PortalDataException(
					"Exception occurred while fetching View Object for the View : " + viewName + " !", ex);

		}

		return view;

	}

	@Override
	public List<Params> getAllParamsList() throws PortalDataException {
		List<Params> paramsList = new ArrayList<Params>();
		log.info("Get Params Table Info -DAO Call!");

		try {
			paramsList = jdbcTemplatePortal.query(AppConstants.AllParamsSQL,
					new ColumnRowMapper<Params>(Params.class, true));
			log.info("Successfully completed Get Params Table Info -DAO Call!");
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching Params Table Info ! " + daEx.getMessage());
			throw new PortalDataException("DataAccessException occurred while fetching Params Table Info !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching Params Table Info ! " + ex.getMessage());
			throw new PortalDataException("Exception occurred while fetching Params Table Info !", ex);

		}
		return paramsList;

	}

	@Override
	public List<Params> getParamsList(String viewName) throws PortalDataException {
		List<Params> paramsList = new ArrayList<Params>();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("viewName", viewName);
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.ParamsSQL, paramsMap);
			log.info("Get Params List for the View : {} -DAO Call!", viewName);

			paramsList = jdbcTemplatePortal.query(queryToExecute, new ColumnRowMapper<Params>(Params.class, true));
			log.info("Successfully completed Get Params List for the View : {} -DAO Call!", viewName);
		} catch (DataAccessException daEx) {
			log.error(
					"DataAccessException occurred while fetching Params List for the View : {} ! " + daEx.getMessage(),
					viewName);
			throw new PortalDataException(
					"DataAccessException occurred while fetching Params List for the View : " + viewName + " !", daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching Params List for the View : {} ! " + ex.getMessage(), viewName);
			throw new PortalDataException(
					"Exception occurred while fetching Params List for the View : " + viewName + " !", ex);

		}
		return paramsList;

	}

	@Override
	public String getDefaultValue(String defaultValueSQL) throws PortalDataException {
		log.info("Execute defaultValueSQL : {} -DAO Call!", defaultValueSQL);
		List<String> defaultValues = new ArrayList<String>();
		String defaultValue = "";
		try {
			if (defaultValueSQL != null && !defaultValueSQL.isEmpty()) {
				defaultValues = jdbcTemplateCPBDW.queryForList(defaultValueSQL, String.class);
			}
			log.info("Successfully executed SQL -DAO Call!", defaultValueSQL);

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
				log.info("Execute valueLookupSQL : {} -DAO Call!", valueLookupSQL);
				valueLookUp = jdbcTemplateCPBDW.queryForList(valueLookupSQL, String.class);
				log.info("Successfully executed SQL -DAO Call!", valueLookupSQL);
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

	@Override
	public List<UserPreference> getUserPreferences(String userId) throws PortalDataException {
		List<UserPreference> userPreferencesList = new ArrayList<UserPreference>();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("userId", userId);
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesSQL, paramsMap);
			log.info("Get User Preferences for the userId : {} -DAO Call!", userId);
			userPreferencesList = jdbcTemplatePortal.query(queryToExecute,
					new ColumnRowMapper<UserPreference>(UserPreference.class, true));
			log.info("Successfully fetched User Preferences for the userId : {} -DAO Call!", userId);
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while fetching User Preferences for the userId : {} ! "
					+ daEx.getMessage(), userId);
			throw new PortalDataException(
					"DataAccessException occurred while fetching User Preferences for the userId : " + userId + " !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while fetching User Preferences for the userId : {} ! " + ex.getMessage(),
					userId);
			throw new PortalDataException(
					"Exception occurred while fetching User Preferences for the userId : " + userId + " !", ex);

		}

		return userPreferencesList;

	}

	@Override
	public void saveUserPreferences(String userId, int viewId, Map<String, Object> paramsMap)
			throws PortalDataException {
		log.info("Saving userpreferences for userId : {} and viewId : {} -DAO Call!", userId, viewId);
		try {
			for (String key : paramsMap.keySet()) {

				Map<String, Object> userPfParamsMap = new HashMap<String, Object>();
				userPfParamsMap.put("userId", userId);
				userPfParamsMap.put("viewId", viewId);
				userPfParamsMap.put("paramName", key);
				userPfParamsMap.put("paramValue", paramsMap.get(key));
				String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesMergeSQL,
						userPfParamsMap);
				log.info("Executing SQL : {} -DAO Call!", queryToExecute);
				jdbcTemplatePortal.update(queryToExecute);

			}
			log.info("Successfully saved userpreferences for userId : {} and viewId : {} -DAO Call!", userId, viewId);
		} catch (DataAccessException daEx) {
			log.error("DataAccessException occurred while saving User Preferences for the userId : {} ! "
					+ daEx.getMessage(), userId);
			throw new PortalDataException(
					"DataAccessException occurred while saving User Preferences for the userId : " + userId + " !",
					daEx);

		} catch (Exception ex) {
			log.error("Exception occurred while saving User Preferences for the userId : {} ! " + ex.getMessage(),
					userId);
			throw new PortalDataException(
					"Exception occurred while saving User Preferences for the userId : " + userId + " !", ex);
		}
	}

}
