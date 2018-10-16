package com.cantor.dataquery.api.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.cantor.dataquery.api.config.CacheConfig;
import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.CommonsDAO;
import com.cantor.dataquery.api.dao.DataQueryDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.cantor.dataquery.api.service.DataQueryService;
import com.cantor.dataquery.api.utils.DataQueryUtils;
import com.cantor.dataquery.api.vo.ParamDetails;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;

import lombok.extern.slf4j.Slf4j;

@Service("dataQueryService")
@Slf4j
public class DataQueryServiceImpl implements DataQueryService {

	@Autowired
	private CommonsDAO commonsDAO;

	@Autowired
	private DataQueryDAO dataQueryDAO;

	private LoadingCache<String, Map<String, List<UserPreference>>> userPreferencesCache = CacheBuilder.newBuilder()
			.expireAfterWrite(AppConstants.CACHE_EXPIRATION_TIME, TimeUnit.MINUTES)
			.removalListener(new RemovalListener<String, Map<String, List<UserPreference>>>() {

				@Override
				public void onRemoval(RemovalNotification<String, Map<String, List<UserPreference>>> notification) {
					log.info("Key : {} removed from Cache!", notification.getKey());

				}
			}).build(new CacheLoader<String, Map<String, List<UserPreference>>>() {

				@Override
				public Map<String, List<UserPreference>> load(String userId) throws Exception {

					return (Map<String, List<UserPreference>>) getUserPreferences(userId);
				}

			});

	@Cacheable(value = CacheConfig.VIEW_PARAMS_MAP)
	@Override
	public List<ViewParamDetailsMap> getViewParamDetailsMap() throws PortalServiceException {
		List<ViewParamDetailsMap> viewParamsMap = new ArrayList<ViewParamDetailsMap>();
		log.info("Get ViewParamDetailsMap -Service Call!");
		try {
			List<View> viewList = commonsDAO.getAllViewsList();
			List<Params> paramsList = commonsDAO.getAllParamsList();
			List<ParamDetails> paramDetails = null;
			List<String> valueLookUp = null;
			String defaultValue = "";

			for (View view : viewList) {

				String viewName = view.getViewName();
				paramDetails = new ArrayList<ParamDetails>();

				for (Params params : paramsList) {
					if (params.getViewId() == view.getViewId()) {
						defaultValue = commonsDAO.getDefaultValue(params.getDefaultValueSQL());
						valueLookUp = commonsDAO.getValueLookup(params.getValueLookUpSQL());

						paramDetails.add(new ParamDetails(params.getParamLabel(), params.getParamName(),
								params.getParamType(), params.getIsMandatory(), defaultValue, valueLookUp));
					}

				}

				viewParamsMap.add(new ViewParamDetailsMap(viewName, paramDetails));
			}
			log.info("Successfully completed Get ViewParamDetailsMap -Service Call!");
		} catch (PortalDataException pdEx) {
			log.error("PortalDataException occured while Fetching ViewParamDetailsMap !");
			throw new PortalServiceException("PortalDataException occured while Fetching ViewParamDetailsMap !", pdEx);

		} catch (Exception ex) {
			log.error("Exception occured while Fetching ViewParamDetailsMap !");
			throw new PortalServiceException("Exception occured while Fetching ViewParamDetailsMap !", ex);
		}
		return viewParamsMap;
	}

	@Override
	public Map<String, Object> getGridData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException {
		log.info("Fetch Grid Data for the View : {} -Service Call!", viewName);
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

		List<String> paramsFromUI = new ArrayList<String>(paramsMap.keySet());

		if (DataQueryUtils.validateParams(viewName, paramsFromUI)) {
			try {
				View viewObject = commonsDAO.getViewObject(viewName);
				List<Params> paramsList = commonsDAO.getParamsList(viewName);
				String underlyingSQL = viewObject.getUnderlyingSQL();
				String queryToExecute = DataQueryUtils.buildQuery(underlyingSQL, paramsList, paramsMap);
				resultMap = dataQueryDAO.getGridData(viewName, queryToExecute);
				log.info("Successfully Fetched Grid Data for the View : {} -Service Call!", viewName);
			} catch (PortalDataException pdEx) {
				log.error("PortalDataException occured while fetching data for the View : " + viewName);
				throw new PortalServiceException(
						"PortalDataException occured while fetching data for the View : " + viewName, pdEx);

			} catch (Exception ex) {
				log.error("Exception occured while fetching data for the View : " + viewName + ex.getMessage());
				throw new PortalServiceException("Exception occured while fetching data for the View : " + viewName,
						ex);
			}
		} else {
			log.error(
					"PortalServiceException occured while validating parameters for the View : {} ! ValidationError : {}",
					viewName, DataQueryUtils.validationMessages.get(viewName));
			throw new PortalServiceException(DataQueryUtils.validationMessages.get(viewName));
		}

		return resultMap;

	}

	@Override
	public Map<String, Object> getTradeData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException {
		log.info("Fetch grid data for the View : {} -Service Call!", viewName);
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

		List<String> paramsFromUI = new ArrayList<String>(paramsMap.keySet());

		if (DataQueryUtils.validateParams(viewName, paramsFromUI)) {

			try {

				View viewObject = commonsDAO.getViewObject(viewName);
				List<Params> paramsList = commonsDAO.getParamsList(viewName);
				String processSQL1 = AppConstants.P3_TRADE_SQL1;
				String processSQL2 = AppConstants.P3_TRADE_SQL2;
				processSQL1 = DataQueryUtils.buildQuery(processSQL1, paramsList, paramsMap);
				processSQL2 = DataQueryUtils.buildQuery(processSQL2, paramsList, paramsMap);
				String queryToExecute = viewObject.getUnderlyingSQL();

				resultMap = dataQueryDAO.getP3Trade(viewName, queryToExecute, processSQL1, processSQL2);
				log.info("Successfully fetched grid data for the View : {} -Service Call!", viewName);
			} catch (PortalDataException pdEx) {
				log.error("PortalDataException occured while fetching data for the View : " + viewName);
				throw new PortalServiceException(pdEx.getMessage());

			} catch (Exception ex) {
				log.error("Exception occured while fetching data for the View : " + viewName);
				throw new PortalServiceException(ex.getMessage());

			}
		} else {
			log.error(
					"PortalServiceException occured while validating parameters for the View : {} ! ValidationError : {}",
					viewName, DataQueryUtils.validationMessages.get(viewName));
			throw new PortalServiceException(DataQueryUtils.validationMessages.get(viewName));
		}
		return resultMap;

	}

	@Override
	public Map<String, List<UserPreference>> getUserPreferences(String userId) throws PortalServiceException {
		Map<String, List<UserPreference>> userPreferencesMap = new HashMap<String, List<UserPreference>>();
		List<UserPreference> userPreferenceList = null;
		try {
			List<View> viewList = commonsDAO.getAllViewsList();
			log.info("Get User Preferences for the userId : {} -Service Call!", userId);
			List<UserPreference> userPreferences = commonsDAO.getUserPreferences(userId);

			for (View view : viewList) {
				String viewName = view.getViewName();
				userPreferenceList = new ArrayList<UserPreference>();
				for (UserPreference userPreference : userPreferences) {
					if (view.getViewName().equalsIgnoreCase(userPreference.getViewName())) {
						userPreferenceList.add(userPreference);
					}
				}
				if (userPreferenceList.size() > 0)
					userPreferencesMap.put(viewName, userPreferenceList);
			}
			log.info("Successfully fetched User Preferences for the userId : {} -Service Call!", userId);
		} catch (PortalDataException pdEx) {
			log.error("PortalDataException occured while fetching User Preferences for the userId : " + userId);
			throw new PortalServiceException(
					"PortalDataException occured while fetching User Preferences for the userId : " + userId, pdEx);

		} catch (Exception ex) {
			log.error("Exception occured while fetching User Preferences for the userId : " + userId);
			throw new PortalServiceException(
					"Exception occured while fetching User Preferences for the userId : " + userId, ex);
		}
		return userPreferencesMap;
	}

	@Override
	public void saveUserPreferences(String userId, String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException {
		try {
			View viewObject = commonsDAO.getViewObject(viewName);
			log.info("Save User Preferences for the userId : {} -Service Call!", userId);
			commonsDAO.saveUserPreferences(userId, viewObject.getViewId(), paramsMap);
			log.info("Successfully Saved User Preferences for the userId : {} -Service Call!", userId);
		} catch (PortalDataException pdEx) {
			log.error("PortalDataException occured while saving User Preferences for the userId : " + userId);
			throw new PortalServiceException(
					"PortalDataException occured while saving User Preferences for the userId : " + userId, pdEx);

		} catch (Exception ex) {
			log.error("Exception occured while saving User Preferences for the userId : " + userId);
			throw new PortalServiceException(
					"Exception occured while saving User Preferences for the userId : " + userId, ex);
		}

	}

	@Override
	public Map<String, List<UserPreference>> getUserPreferencesCache(String userId) throws PortalServiceException {
		try {
			return (Map<String, List<UserPreference>>) this.userPreferencesCache.get(userId);
		} catch (ExecutionException eEx) {
			log.error("ExecutionException occured while fetching User Preferences for the userId : " + userId);
			throw new PortalServiceException(
					"ExecutionException occured while fetching User Preferences for the userId : " + userId, eEx);
		}
	}

	@Override
	public void clearUserPreferencesCache(String userId) {
		this.userPreferencesCache.invalidate(userId);

	}

}
