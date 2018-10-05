package com.cantor.dataquery.api.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.cantor.dataquery.api.config.CacheConfig;
import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.CPBDWDAO;
import com.cantor.dataquery.api.dao.P3SybaseDAO;
import com.cantor.dataquery.api.dao.P3SybaseSingleConDAO;
import com.cantor.dataquery.api.dao.PortalDAO;
import com.cantor.dataquery.api.dao.domain.Params;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.dao.domain.View;
import com.cantor.dataquery.api.exception.PortalDataException;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.cantor.dataquery.api.service.DataQueryService;
import com.cantor.dataquery.api.utils.DataQueryUtils;
import com.cantor.dataquery.api.vo.ParamDetails;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;

import lombok.extern.slf4j.Slf4j;

@Service("dataQueryService")
@Slf4j
public class DataQueryServiceImpl implements DataQueryService {

	@Autowired
	private PortalDAO portalDAO;

	@Autowired
	private CPBDWDAO cpbdwDAO;

	@Autowired
	private P3SybaseDAO p3SybaseDAO;

	@Autowired
	private P3SybaseSingleConDAO p3SybaseSingleConDAO;

	private Map<String, String> validationMessages = new HashMap<String, String>();

	@PostConstruct
	public void init() {
		validationMessages.put(AppConstants.DW_CLIENT_SUB_ACCOUNT, AppConstants.DW_CLIENT_SUB_ACCOUNT_MSG);
		validationMessages.put(AppConstants.DW_BROKER_MAPPING, AppConstants.DW_BROKER_MAPPING_MSG);
		validationMessages.put(AppConstants.P3_POSITION_QUERY, AppConstants.P3_POSITION_QUERY_MSG);
		validationMessages.put(AppConstants.P3_CASH_JOURNALS_QUERY, AppConstants.P3_CASH_JOURNALS_QUERY_MSG);
		validationMessages.put(AppConstants.P3_TRADE_QUERY, AppConstants.P3_TRADE_QUERY_MSG);

	}

	@Cacheable(CacheConfig.VIEW_PARAMS_MAP)
	@Override
	public List<ViewParamDetailsMap> getViewParamDetailsMap() throws PortalServiceException {
		List<ViewParamDetailsMap> viewParamsMap = new ArrayList<ViewParamDetailsMap>();
		log.info("Get VIEW_PARAMS_MAP -Service Call!");
		try {
			List<View> viewList = portalDAO.getAllViewsList();
			List<Params> paramsList = portalDAO.getAllParamsList();

			List<ParamDetails> paramDetails = null;
			for (View view : viewList) {

				String viewName = view.getViewName();
				paramDetails = new ArrayList<ParamDetails>();

				for (Params params : paramsList) {
					if (params.getViewId() == view.getViewId()) {
						List<String> valueLookUp = null;
						String defaultValue = "";
						if (params.getParamName().equalsIgnoreCase(AppConstants.PARAM_FIRM_NBR)
								|| params.getParamName().equalsIgnoreCase(AppConstants.PARAM_TRADE_DATE_START)
								|| params.getParamName().equalsIgnoreCase(AppConstants.PARAM_TRADE_DATE_END)
								|| params.getParamName().equalsIgnoreCase(AppConstants.PARAM_ENTRY_DATE_START)
								|| params.getParamName().equalsIgnoreCase(AppConstants.PARAM_ENTRY_DATE_END)) {
							defaultValue = cpbdwDAO.getDefaultValue(params.getDefaultValueSQL());
							valueLookUp = cpbdwDAO.getValueLookup(params.getValueLookUpSQL());
						}

						paramDetails.add(new ParamDetails(params.getParamLabel(), params.getParamName(),
								params.getParamType(), params.getIsMandatory(), defaultValue, valueLookUp));
					}

				}

				viewParamsMap.add(new ViewParamDetailsMap(viewName, paramDetails));
			}
			log.info("Successfully completed Get VIEW_PARAMS_MAP -Service Call!");
		} catch (PortalDataException pdEx) {
			log.error("PortalDataException occured while Fetching VIEW_PARAMS_MAP !");
			throw new PortalServiceException("PortalDataException occured while Fetching VIEW_PARAMS_MAP !", pdEx);

		} catch (Exception ex) {
			log.error("Exception occured while Fetching VIEW_PARAMS_MAP !");
			throw new PortalServiceException("Exception occured while Fetching VIEW_PARAMS_MAP !", ex);
		}
		return viewParamsMap;
	}

	@Override
	public Map<String, Object> getGridData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException {
		log.info("Fetch Grid Data for View : {} -Service Call!", viewName);
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

		List<String> paramsFromUI = new ArrayList<String>(paramsMap.keySet());

		if (DataQueryUtils.validateParams(viewName, paramsFromUI)) {
			try {
				log.info("Fetch View Object for View : {} -Service Call!", viewName);
				View viewObject = portalDAO.getViewsObject(viewName);
				log.info("Successfully Fetched View Object for View : {} -Service Call!", viewName);
				String underlyingSQL = viewObject.getUnderlyingSQL();

				log.info("Fetch Params List for View : {} -Service Call!", viewName);
				List<Params> paramsList = portalDAO.getParamsList(viewName);
				log.info("Successfully Fetched Params List for View : {} -Service Call!", viewName);

				for (Params params : paramsList) {
					if (paramsFromUI.contains(params.getParamName())) {
						underlyingSQL = underlyingSQL + " " + params.getUnderlyingSQLFilter();

					}
				}

				if (viewName.equalsIgnoreCase(AppConstants.DW_CLIENT_SUB_ACCOUNT)) {
					resultMap = cpbdwDAO.getClientSubAccount(underlyingSQL, paramsMap);
				} else if (viewName.equalsIgnoreCase(AppConstants.DW_BROKER_MAPPING)) {
					resultMap = cpbdwDAO.getBrokerMapping(underlyingSQL, paramsMap);
				} else if (viewName.equalsIgnoreCase(AppConstants.P3_POSITION_QUERY)) {
					resultMap = p3SybaseDAO.getP3Position(underlyingSQL, paramsMap);
				} else if (viewName.equalsIgnoreCase(AppConstants.P3_CASH_JOURNALS_QUERY)) {
					resultMap = p3SybaseDAO.getP3CashJournals(underlyingSQL, paramsMap);
				} else if (viewName.equalsIgnoreCase(AppConstants.T0_POSITIONS_IN_PRIME)) {
					resultMap = p3SybaseDAO.getT0PositionsInPrime(underlyingSQL, paramsMap);
				}
				log.info("Successfully Fetched Grid Data for View : {} -Service Call!", viewName);
			} catch (PortalDataException pdEx) {
				log.error("PortalDataException occured while fetching data for the viewName : " + viewName);
				throw new PortalServiceException(
						"PortalDataException occured while fetching data for the viewName : " + viewName, pdEx);

			} catch (Exception ex) {
				log.error("Exception occured while fetching data for the viewName : " + viewName);
				throw new PortalServiceException("Exception occured while fetching data for the viewName : " + viewName,
						ex);
			}
		} else {
			log.error("PortalServiceException occured while validating parameters for the viewName : {} ! ValidationError : {}",
					viewName, validationMessages.get(viewName));
			throw new PortalServiceException(validationMessages.get(viewName));
		}

		return resultMap;

	}

	@Override
	public Map<String, Object> getTradeData(String viewName, Map<String, Object> paramsMap)
			throws PortalServiceException {
		log.info("Fetch Grid Data for View : {} -Service Call!", viewName);
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

		List<String> paramsFromUI = new ArrayList<String>(paramsMap.keySet());

		if (DataQueryUtils.validateParams(viewName, paramsFromUI)) {

			try {

				log.info("Fetch View Object for View : {} -Service Call!", viewName);
				View viewObject = portalDAO.getViewsObject(viewName);
				log.info("Successfully Fetched View Object for View : {} -Service Call!", viewName);
				log.info("Fetch Params List for View : {} -Service Call!", viewName);
				List<Params> paramsList = portalDAO.getParamsList(viewName);
				log.info("Successfully Fetched Params List for View : {} -Service Call!", viewName);
				resultMap = p3SybaseSingleConDAO.getP3Trade(viewObject, paramsList, paramsMap);

			} catch (PortalDataException pdEx) {
				log.error("PortalDataException occured while fetching data for the viewName : " + viewName);
				throw new PortalServiceException(pdEx.getMessage());

			} catch (Exception ex) {
				log.error("Exception occured while fetching data for the viewName : " + viewName);
				throw new PortalServiceException(ex.getMessage());

			}
		} else {
			log.error("PortalServiceException occured while validating parameters for the viewName : {} ! ValidationError : {}",
					viewName, validationMessages.get(viewName));
			throw new PortalServiceException(validationMessages.get(viewName));
		}
		return resultMap;

	}

	@Override
	public Map<String, List<UserPreference>> getUserPreferences(String userId) throws PortalServiceException {
		Map<String, List<UserPreference>> userPreferencesMap = new HashMap<String, List<UserPreference>>();
		List<UserPreference> userPreferenceList = null;
		try {
			List<View> viewList = portalDAO.getAllViewsList();
			log.info("Get User Preferences for the userId : {} -Service Call!", userId);
			List<UserPreference> userPreferences = portalDAO.getUserPreferences(userId);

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
			log.info("Successfully Fetched User Preferences for the userId : {} -Service Call!", userId);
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
		log.info("Fetch View Object for View : {} -Service Call!", viewName);
		try {
			View viewObject = portalDAO.getViewsObject(viewName);
			log.info("Successfully Fetched View Object for View : {} -Service Call!", viewName);
			log.info("Save User Preferences for the userId : {} -Service Call!", userId);
			portalDAO.saveUserPreferences(userId, viewObject.getViewId(), paramsMap);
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

}
