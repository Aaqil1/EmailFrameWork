package com.cantor.dataquery.api.controller;

import java.io.IOException;
import java.util.Collections;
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
import com.cantor.dataquery.api.service.DataQueryService;
import com.cantor.dataquery.api.vo.ViewParamDetailsMap;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class DataQueryController {

	@Autowired
	private DataQueryService dataQueryService;

	@RequestMapping(value = "/", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public String getIndex() {
		log.debug("getIndex() Index page -Controller Call!");
		return AppConstants.INDEX_PAGE_TEXT;
	}

	@RequestMapping(value = "/getViewParamDetailsMap", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ViewParamDetailsMap> getViewParamDetailsMap() {
		log.debug("getViewParamDetailsMap() Get VIEW_PARAMS_MAP -Controller Call!");
		return dataQueryService.getViewParamDetailsMap();
	}

	@RequestMapping(value = "/getUserPreferences", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, List<UserPreference>> getUserPreferences(HttpServletRequest httpServletRequest) {
		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);
		Map<String, List<UserPreference>> userPreferences = new HashMap<String, List<UserPreference>>();
		if (userId != null && !userId.isEmpty()) {
			log.debug("getUserPreferences() Get user preferences for userId : {} -Controller Call!", userId);
			userPreferences = dataQueryService.getUserPreferences(userId);
			log.debug("getUserPreferences() Successfully fetched user preferences for userId : {} -Controller Call!",
					userId);
		} else {
			log.debug("getUserPreferences() UserId is {}. Unable to fetch user preferences -Controller Call!", userId);
		}

		return userPreferences;

	}

	@CacheEvict(value = CacheConfig.VIEW_PARAMS_MAP, allEntries = true)
	@RequestMapping(value = "/clearCache", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> clearCache() {
		log.debug("clearCache() Clear VIEW_PARAMS_MAP Cache -Controller Call!");
		return new ResponseEntity<String>("Cache Cleared!", HttpStatus.OK);
	}

	@RequestMapping(value = "/getGridData", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> getGridData(HttpServletRequest httpServletRequest,
			@RequestParam("viewName") String viewName, @RequestParam("paramsMap") String paramsMapJson)
			throws JsonParseException, JsonMappingException, IOException {

		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);

		log.debug("getGridData() Fetch Grid Data for View : {} -Controller Call!", viewName);
		log.debug("getGridData() Convert paramsMapJson to Object -Controller Call!");
		paramsMap = objectMapper.readValue(paramsMapJson, new TypeReference<Map<String, Object>>() {
		});
		paramsMap.values().removeAll(Collections.singleton("")); // remove params with no value
		log.debug("getGridData() Successfully converted paramsMapJson to Object -Controller Call!");
		if (userId != null && !userId.isEmpty()) {
			log.debug("getGridData() Saving user preferences for the userId :{} -Controller Call!", userId);
			dataQueryService.saveUserPreferences(userId, viewName, paramsMap);
			log.debug("getGridData() Successfully saved user preferences for the userId :{} -Controller Call!", userId);
		} else {
			log.debug("getGridData() UserId is {}. Unable to save user preferences -Controller Call!", userId);
		}
		return dataQueryService.getGridData(viewName, paramsMap);
	}

	@RequestMapping(value = "/getTradeData", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> getTradeData(HttpServletRequest httpServletRequest,
			@RequestParam("viewName") String viewName, @RequestParam("paramsMap") String paramsMapJson)
			throws JsonParseException, JsonMappingException, IOException {

		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		String userId = httpServletRequest.getHeader(AppConstants.Header_LoginId);

		log.debug("getTradeData() Fetch Grid Data for View : {} -Controller Call!", viewName);
		log.debug("getTradeData() Convert paramsMapJson to Object -Controller Call!");
		paramsMap = objectMapper.readValue(paramsMapJson, new TypeReference<Map<String, Object>>() {
		});
		paramsMap.values().removeAll(Collections.singleton("")); // remove params with no value
		log.debug("getTradeData() Successfully converted paramsMapJson to Object -Controller Call!");
		if (userId != null && !userId.isEmpty()) {
			log.debug("getTradeData() Saving user preferences for the userId :{} -Controller Call!", userId);
			dataQueryService.saveUserPreferences(userId, viewName, paramsMap);
			log.debug("getTradeData() Successfully saved user preferences for the userId :{} -Controller Call!",
					userId);
		} else {
			log.debug("getTradeData() UserId is {}. Unable to save user preferences -Controller Call!", userId);
		}
		return dataQueryService.getTradeData(viewName, paramsMap);
	}

}
