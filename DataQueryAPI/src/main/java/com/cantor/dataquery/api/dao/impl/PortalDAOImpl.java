package com.cantor.dataquery.api.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.PortalDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("portalDAO")
@Slf4j
public class PortalDAOImpl implements PortalDAO {

	@Autowired
	@Qualifier("jdbcTemplatePortal")
	protected JdbcTemplate jdbcTemplatePortal;

	@Override
	public List<View> getAllViewsList() throws PortalDataException {
		List<View> viewList = new ArrayList<View>();
		log.debug("Get View Table Info -DAO Call!");
		try {
			viewList = jdbcTemplatePortal.query(AppConstants.AllViewsSQL, new RowMapper<View>() {

				@Override
				public View mapRow(ResultSet rs, int rowNum) throws SQLException {
					View view = new View();
					view.setViewId(rs.getInt("VIEW_ID"));
					view.setViewName(rs.getString("VIEW_NAME"));
					view.setUnderlyingSQL(rs.getString("UNDERLYING_SQL"));
					view.setCreatedOn(rs.getTimestamp("CREATED_ON"));
					view.setCreatedBy(rs.getString("CREATED_BY"));
					return view;
				}

			});
			log.debug("Successfully completed Get Views Table Info -DAO Call!");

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
	public View getViewsObject(String viewName) throws PortalDataException {
		View view = new View();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("viewName", viewName);
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.ViewsSQL, paramsMap);
			log.debug("Get View Object for the View : {} -DAO Call!", viewName);

			view = jdbcTemplatePortal.queryForObject(queryToExecute, new RowMapper<View>() {

				@Override
				public View mapRow(ResultSet rs, int rowNum) throws SQLException {
					View view = new View();
					view.setViewId(rs.getInt("VIEW_ID"));
					view.setViewName(rs.getString("VIEW_NAME"));
					view.setUnderlyingSQL(rs.getString("UNDERLYING_SQL"));
					view.setCreatedOn(rs.getTimestamp("CREATED_ON"));
					view.setCreatedBy(rs.getString("CREATED_BY"));
					return view;
				}

			});
			log.debug("Successfully completed Get View Object for the View : {} -DAO Call!", viewName);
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
		log.debug("Get Params Table Info -DAO Call!");

		try {
			paramsList = jdbcTemplatePortal.query(AppConstants.AllParamsSQL, new RowMapper<Params>() {

				@Override
				public Params mapRow(ResultSet rs, int rowNum) throws SQLException {
					Params params = new Params();
					params.setViewId(rs.getInt("VIEW_ID"));
					params.setParamLabel(rs.getString("PARAM_LABEL"));
					params.setParamName(rs.getString("PARAM_NAME"));
					params.setParamType(rs.getString("PARAM_TYPE"));
					params.setIsMandatory(rs.getString("IS_MANDATORY"));
					params.setDefaultValueSQL(rs.getString("DEFAULT_VALUE_SQL"));
					params.setValueLookUpSQL(rs.getString("VALUE_LOOKUP_SQL"));
					params.setUnderlyingSQLFilter(rs.getString("UNDERLYING_SQL_FILTER"));
					params.setCreatedOn(rs.getTimestamp("CREATED_ON"));
					params.setCreatedBy(rs.getString("CREATED_BY"));
					return params;
				}

			});
			log.debug("Successfully completed Get Params Table Info -DAO Call!");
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
			log.debug("Get Params List for the View : {} -DAO Call!", viewName);

			paramsList = jdbcTemplatePortal.query(queryToExecute, new RowMapper<Params>() {

				@Override
				public Params mapRow(ResultSet rs, int rowNum) throws SQLException {
					Params params = new Params();
					params.setViewId(rs.getInt("VIEW_ID"));
					params.setParamLabel(rs.getString("PARAM_LABEL"));
					params.setParamName(rs.getString("PARAM_NAME"));
					params.setParamType(rs.getString("PARAM_TYPE"));
					params.setIsMandatory(rs.getString("IS_MANDATORY"));
					params.setDefaultValueSQL(rs.getString("DEFAULT_VALUE_SQL"));
					params.setValueLookUpSQL(rs.getString("VALUE_LOOKUP_SQL"));
					params.setUnderlyingSQLFilter(rs.getString("UNDERLYING_SQL_FILTER"));
					params.setCreatedOn(rs.getTimestamp("CREATED_ON"));
					params.setCreatedBy(rs.getString("CREATED_BY"));
					return params;
				}

			});
			log.debug("Successfully completed Get Params List for the View : {} -DAO Call!", viewName);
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
	public List<UserPreference> getUserPreferences(String userId) throws PortalDataException {
		List<UserPreference> userPreferencesList = new ArrayList<UserPreference>();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("userId", userId);
		try {
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesSQL, paramsMap);
			log.debug("Get User Preferences for the userId : {} -DAO Call!", userId);
			userPreferencesList = jdbcTemplatePortal.query(queryToExecute, new RowMapper<UserPreference>() {

				@Override
				public UserPreference mapRow(ResultSet rs, int rowNum) throws SQLException {
					UserPreference userPreference = new UserPreference();
					userPreference.setViewName(rs.getString("VIEW_NAME"));
					userPreference.setParamName(rs.getString("PARAM_NAME"));
					userPreference.setParamValue(rs.getString("PARAM_VALUE"));
					return userPreference;
				}

			});
			log.debug("Successfully Fetched User Preferences for the userId : {} -DAO Call!", userId);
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
		log.debug("Saving userpreferences for userId : {} and viewId : {} -DAO Call!", userId, viewId);
		try {
			for (String key : paramsMap.keySet()) {

				Map<String, Object> userPfParamsMap = new HashMap<String, Object>();
				userPfParamsMap.put("userId", userId);
				userPfParamsMap.put("viewId", viewId);
				userPfParamsMap.put("paramName", key);
				userPfParamsMap.put("paramValue", paramsMap.get(key));
				String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesMergeSQL,
						userPfParamsMap);
				log.debug("Executing SQL : {} -DAO Call!", queryToExecute);
				jdbcTemplatePortal.update(queryToExecute);

			}
			log.debug("Successfully saved userpreferences for userId : {} and viewId : {} -DAO Call!", userId, viewId);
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
