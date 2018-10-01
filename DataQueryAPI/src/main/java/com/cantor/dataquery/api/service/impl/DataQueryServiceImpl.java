package com.cantor.dataquery.api.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
import com.cantor.dataquery.api.service.DataQueryService;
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

	@Cacheable(CacheConfig.VIEW_PARAMS_MAP)
	@Override
	public List<ViewParamDetailsMap> getViewParamDetailsMap() {
		log.debug("getViewParamDetailsMap() Get VIEW_PARAMS_MAP -Service Call!");
		List<View> viewList = portalDAO.getAllViewsList();
		List<Params> paramsList = portalDAO.getAllParamsList();

		List<ViewParamDetailsMap> viewParamsMap = new ArrayList<ViewParamDetailsMap>();
		List<ParamDetails> paramDetails =null;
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
		log.debug("getViewParamDetailsMap() Successfully completed Get VIEW_PARAMS_MAP -Service Call!");
		return viewParamsMap;
	}

	@Override
	public Map<String, Object> getGridData(String viewName, Map<String, Object> paramsMap) {
		log.debug("getGridData() Fetch Grid Data for View : {} -Service Call!", viewName);
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();

		log.debug("getGridData() Fetch View Object for View : {} -Service Call!", viewName);
		View viewObject = portalDAO.getViewsObject(viewName);
		log.debug("getGridData() Successfully Fetched View Object for View : {} -Service Call!", viewName);
		String underlyingSQL = viewObject.getUnderlyingSQL();

		List<String> listOfParams = new ArrayList<String>(paramsMap.keySet());
		log.debug("getGridData() Fetch Params List for View : {} -Service Call!", viewName);
		List<Params> paramsList = portalDAO.getParamsList(viewName);
		log.debug("getGridData() Successfully Fetched Params List for View : {} -Service Call!", viewName);

		for (Params params : paramsList) {
			if (listOfParams.contains(params.getParamName())) {
				underlyingSQL = underlyingSQL + " " + params.getUnderlyingSQLFilter();

			}

		}

		if (viewName.equalsIgnoreCase(AppConstants.DW_CLIENT_SUB_ACCOUNT))
			resultMap = cpbdwDAO.getClientSubAccount(underlyingSQL, paramsMap);
		else if (viewName.equalsIgnoreCase(AppConstants.DW_BROKER_MAPPING))
			resultMap = cpbdwDAO.getBrokerMapping(underlyingSQL, paramsMap);
		else if (viewName.equalsIgnoreCase(AppConstants.P3_POSITION_QUERY))
			resultMap = p3SybaseDAO.getP3Position(underlyingSQL, paramsMap);
		else if (viewName.equalsIgnoreCase(AppConstants.P3_CASH_JOURNALS_QUERY))
			resultMap = p3SybaseDAO.getP3CashJournals(underlyingSQL, paramsMap);
		else if (viewName.equalsIgnoreCase(AppConstants.T0_POSITIONS_IN_PRIME))
			resultMap = p3SybaseDAO.getT0PositionsInPrime(underlyingSQL, paramsMap);
		log.debug("getGridData() Successfully Fetched Grid Data for View : {} -Service Call!", viewName);

		return resultMap;

	}

	@Override
	public Map<String, Object> getTradeData(String viewName, Map<String, Object> paramsMap) {
		log.debug("getTradeData() Fetch Grid Data for View : {} -Service Call!", viewName);
		log.debug("getTradeData() Fetch View Object for View : {} -Service Call!", viewName);
		View viewObject = portalDAO.getViewsObject(viewName);
		log.debug("getTradeData() Successfully Fetched View Object for View : {} -Service Call!", viewName);
		log.debug("getTradeData() Fetch Params List for View : {} -Service Call!", viewName);
		List<Params> paramsList = portalDAO.getParamsList(viewName);
		log.debug("getTradeData() Successfully Fetched Params List for View : {} -Service Call!", viewName);
		return p3SybaseSingleConDAO.getP3Trade(viewObject, paramsList, paramsMap);

	}

	@Override
	public Map<String, List<UserPreference>> getUserPreferences(String userId) {
		Map<String, List<UserPreference>> userPreferencesMap = new HashMap<String, List<UserPreference>>();
		List<UserPreference> userPreferenceList = null;

		List<View> viewList = portalDAO.getAllViewsList();
		log.debug("getUserPreferences() Get User Preferences for the userId : {} -Service Call!", userId);
		List<UserPreference> userPreferences = portalDAO.getUserPreferences(userId);

		for (View view : viewList) {
			String viewName = view.getViewName();
			userPreferenceList = new ArrayList<UserPreference>();
			for (UserPreference userPreference : userPreferences) {
				if (view.getViewName().equalsIgnoreCase(userPreference.getViewName())) {
					userPreferenceList.add(userPreference);
				}
			}
			if(userPreferenceList.size()>0)
			userPreferencesMap.put(viewName, userPreferenceList);
		}
		log.debug("getUserPreferences() Successfully Fetched User Preferences for the userId : {} -Service Call!", userId);
		return userPreferencesMap;
	}

	@Override
	public void saveUserPreferences(String userId, String viewName, Map<String, Object> paramsMap) {
		log.debug("getTradeData() Fetch View Object for View : {} -Service Call!", viewName);
		View viewObject = portalDAO.getViewsObject(viewName);
		log.debug("getTradeData() Successfully Fetched View Object for View : {} -Service Call!", viewName);
		portalDAO.saveUserPreferences(userId, viewObject.getViewId(), paramsMap);

	}

}
