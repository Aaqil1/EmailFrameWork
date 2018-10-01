package com.cantor.dataquery.api.config;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.cantor.dataquery.api.constants.AppConstants;

import lombok.extern.slf4j.Slf4j;

@Component
@Order(1)
@Slf4j
public class PortalHeadersFilterConfig implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;

		String requestId = req.getHeader(AppConstants.Header_RequestId);
		String loginId = req.getHeader(AppConstants.Header_LoginId);
		String userLastName = req.getHeader(AppConstants.Header_UserLastName);
		String userFirstName = req.getHeader(AppConstants.Header_UserFirstName);
		String userEmail = req.getHeader(AppConstants.Header_UserEmail);
		/*
		 * String userTelephoneNum =
		 * req.getHeader(AppConstants.Header_UserTelephoneNum); String userWorkTitle =
		 * req.getHeader(AppConstants.Header_UserWorkTitle); String userCountry =
		 * req.getHeader(AppConstants.Header_UserCountry); String userStreetAdr =
		 * req.getHeader(AppConstants.Header_UserStreetAddr); String userCompanyName =
		 * req.getHeader(AppConstants.Header_UserCompanyName);
		 */

		// Set Request Headers to Response.
		if (requestId != null && !requestId.isEmpty())
			res.addHeader(AppConstants.Header_RequestId, requestId);
		if (loginId != null && !loginId.isEmpty())
			res.addHeader(AppConstants.Header_LoginId, loginId);
		if (userLastName != null && !userLastName.isEmpty())
			res.addHeader(AppConstants.Header_UserLastName, userLastName);
		if (userFirstName != null && !userFirstName.isEmpty())
			res.addHeader(AppConstants.Header_UserFirstName, userFirstName);
		if (userEmail != null && !userEmail.isEmpty())
			res.addHeader(AppConstants.Header_UserEmail, userEmail);
		log.debug("Chain request {} : {}", req.getMethod(), req.getRequestURI());
		chain.doFilter(request, response);

	}

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		// TODO Auto-generated method stub

	}

	@Override
	public void destroy() {
		// TODO Auto-generated method stub

	}

}