package com.cantor.dataquery.api.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.PortalDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.utils.DataQueryUtils;

import lombok.extern.slf4j.Slf4j;

@Repository("portalDAO")
@Slf4j
public class PortalDAOImpl implements PortalDAO {

	@Autowired
	@Qualifier("jdbcTemplatePortal")
	protected JdbcTemplate jdbcTemplatePortal;

	@Override
	public List<View> getAllViewsList() {
		log.debug("getAllViewsList() Get Views Table Info -DAO Call!");
		List<View> viewList = jdbcTemplatePortal.query(AppConstants.AllViewsSQL, new RowMapper<View>() {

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
		log.debug("getAllViewsList() Successfully completed Get Views Table Info -DAO Call!");

		return viewList;

	}

	@Override
	public View getViewsObject(String viewName) {
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("viewName", viewName);
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.ViewsSQL, paramsMap);
		log.debug("getViewsObject() Get Views Object for the View : {} -DAO Call!", viewName);
		View views = jdbcTemplatePortal.queryForObject(queryToExecute, new RowMapper<View>() {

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
		log.debug("getViewsObject() Successfully completed Get Views Object for the View : {} -DAO Call!", viewName);

		return views;

	}

	@Override
	public List<Params> getAllParamsList() {
		log.debug("getAllParamsList() Get Params Table Info -DAO Call!");
		List<Params> paramsList = jdbcTemplatePortal.query(AppConstants.AllParamsSQL, new RowMapper<Params>() {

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
		log.debug("getAllParamsList() Successfully completed Get Params Table Info -DAO Call!");

		return paramsList;

	}

	@Override
	public List<Params> getParamsList(String viewName) {
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("viewName", viewName);
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.ParamsSQL, paramsMap);
		log.debug("getParamsList() Get Params List for the View : {} -DAO Call!", viewName);
		List<Params> paramsList = jdbcTemplatePortal.query(queryToExecute, new RowMapper<Params>() {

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
		log.debug("getParamsList() Successfully completed Get Params List for the View : {} -DAO Call!", viewName);
		return paramsList;

	}

	@Override
	public List<UserPreference> getUserPreferences(String userId) {
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		paramsMap.put("userId", userId);
		String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesSQL, paramsMap);
		log.debug("getUserPreferences() Get User Preferences for the userId : {} -DAO Call!", userId);
		List<UserPreference> userPreferencesList = jdbcTemplatePortal.query(queryToExecute,
				new RowMapper<UserPreference>() {

					@Override
					public UserPreference mapRow(ResultSet rs, int rowNum) throws SQLException {
						UserPreference userPreference = new UserPreference();
						userPreference.setViewName(rs.getString("VIEW_NAME"));
						userPreference.setParamName(rs.getString("PARAM_NAME"));
						userPreference.setParamValue(rs.getString("PARAM_VALUE"));
						return userPreference;
					}

				});
		log.debug("getUserPreferences() Successfully Fetched User Preferences for the userId : {} -DAO Call!", userId);

		return userPreferencesList;

	}

	@Override
	public void saveUserPreferences(String userId, int viewId, Map<String, Object> paramsMap) {
		log.debug("saveUserPreferences() Updating userpreferences for userId : {} and viewId : {} -DAO Call!", userId,
				viewId);
		int noOfRows = 0;
		for (String key : paramsMap.keySet()) {

			Map<String, Object> userPfParamsMap = new HashMap<String, Object>();
			userPfParamsMap.put("userId", userId);
			userPfParamsMap.put("viewId", viewId);
			userPfParamsMap.put("paramName", key);
			userPfParamsMap.put("paramValue", paramsMap.get(key));
			String queryToExecute = DataQueryUtils.replaceParamsInSQL(AppConstants.UserPreferencesMergeSQL, userPfParamsMap);
			log.debug("saveUserPreferences() Executing SQL : {} -DAO Call!", queryToExecute);
			noOfRows = jdbcTemplatePortal.update(queryToExecute);

		}
		log.debug(
				"saveUserPreferences() Successfully updated {} rows in userpreferences for userId : {} and viewId : {} -DAO Call!",
				noOfRows, userId, viewId);
	}

}
