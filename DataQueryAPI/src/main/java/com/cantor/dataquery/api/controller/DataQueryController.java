package com.cantor.dataquery.api.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.dataquery.api.config.CacheConfig;
import com.cantor.dataquery.api.constants.AppConstants;
import com.cantor.dataquery.api.dao.domain.UserPreference;
import com.cantor.dataquery.api.exception.PortalServiceException;
import com.cantor.dataquery.api.service.DataQueryService;
import com.cantor.dataquery.api.utils.DataQueryUtils;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class DataQueryController {

	@Autowired
	private DataQueryService dataQueryService;

	@RequestMapping(value = "/", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public String getIndex() {
		log.info("Index page -Controller Call!");
		return AppConstants.INDEX_PAGE_TEXT;
	}

	@RequestMapping(value = "/getViewParamDetailsMap", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ViewParamDetailsMap> getViewParamDetailsMap() throws PortalServiceException {
		log.info("Get VIEW_PARAMS_MAP -Controller Call!");
		return dataQueryService.getViewParamDetailsMap();
	}

	@RequestMapping(value = "/getUserPreferences", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, List<UserPreference>> getUserPreferences(HttpServletRequest httpServletRequest)
			throws PortalServiceException {
		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);
		Map<String, List<UserPreference>> userPreferences = new HashMap<String, List<UserPreference>>();
		if (userId != null && !userId.isEmpty()) {
			log.info("Get user preferences for userId : {} -Controller Call!", userId);
			userPreferences = dataQueryService.getUserPreferencesCache(userId);
			log.info("Successfully fetched user preferences for userId : {} -Controller Call!", userId);
		} else {
			log.info("UserId is {}. Unable to fetch user preferences -Controller Call!", userId);
		}

		return userPreferences;

	}

	@RequestMapping(value = "/saveUserPreferences", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public void saveUserPreferences(HttpServletRequest httpServletRequest, @RequestParam("viewName") String viewName,
			@RequestParam("paramsMap") String paramsMapJson) throws PortalServiceException {

		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);
		Map<String, Object> paramsMap = DataQueryUtils.covertJsonToMap(paramsMapJson);
		if (userId != null && !userId.isEmpty()) {
			log.info("Saving user preferences for the userId :{} -Controller Call!", userId);
			dataQueryService.saveUserPreferences(userId, viewName, paramsMap);
			log.info("Successfully saved user preferences for the userId :{} -Controller Call!", userId);
		} else {
			log.info("UserId is {}. Unable to save user preferences -Controller Call!", userId);
		}

	}

	@CacheEvict(value = CacheConfig.VIEW_PARAMS_MAP, allEntries = true)
	@RequestMapping(value = "/clearViewParamsMapCache", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> clearCache() {
		log.info("Clear ViewParamsMap Cache -Controller Call!");
		return new ResponseEntity<String>("ViewParamsMap Cache Cleared!", HttpStatus.OK);
	}

	@RequestMapping(value = "/clearUserPreferencesCache", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> clearUserPreferencesCache(HttpServletRequest httpServletRequest) {
		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);
		if (userId != null && !userId.isEmpty()) {
			log.info("Clear user preferences cache for the userId :{} -Controller Call!", userId);
			dataQueryService.clearUserPreferencesCache(userId);
			return new ResponseEntity<String>("User Cache Cleared!", HttpStatus.OK);
		} else {
			log.info("UserId is {}. Unable to clear user preferences cache -Controller Call!", userId);
			return new ResponseEntity<String>("Unable to clear User Cache!", HttpStatus.OK);
		}

	}

	@RequestMapping(value = "/getGridData", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> getGridData(@RequestParam("viewName") String viewName,
			@RequestParam("paramsMap") String paramsMapJson) throws PortalServiceException {
		Map<String, Object> paramsMap = DataQueryUtils.covertJsonToMap(paramsMapJson);
		log.info("Fetch Grid Data for View : {} -Controller Call!", viewName);
		return dataQueryService.getGridData(viewName, paramsMap);
	}

	@RequestMapping(value = "/getTradeData", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> getTradeData(@RequestParam("viewName") String viewName,
			@RequestParam("paramsMap") String paramsMapJson) throws PortalServiceException {
		Map<String, Object> paramsMap = DataQueryUtils.covertJsonToMap(paramsMapJson);
		log.info("Fetch Grid Data for View : {} -Controller Call!", viewName);
		return dataQueryService.getTradeData(viewName, paramsMap);
	}

}
