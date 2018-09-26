package com.cantor.cfsecured.portal.reactive.gateway.constants;

public interface CPSPortalConstants {

	// Discover from where? TBD.
	//public static final String Header_PortalInstanceId = "X-cpsportal-instance-name";
	//public static final String Header_PortalServerId = "X-cpsportal-server-id";
	
	public static final String Header_RequestId = "X-cpsportal-req-id";
	public static final String Header_LoginId = "X-cpsportal-loginid";
	
		
	// User Profile details
	public static final String Header_UserLastName = "X-cpsportal-user-lastname";
	public static final String Header_UserFirstName = "X-cpsportal-user-firstname";
	public static final String Header_UserEmail = "X-cpsportal-user-email";
	public static final String Header_UserTelephoneNum = "X-cpsportal-user-tel";
	public static final String Header_UserWorkTitle = "X-cpsportal-user-title";
	public static final String Header_UserCountry = "X-cpsportal-user-country";
	public static final String Header_UserStreetAddr = "X-cpsportal-user-streetaddr";
	public static final String Header_UserCompanyName = "X-cpsportal-user-company";
	
	//authtime (Okta) or session time secs
	//request signature - authtime + userid + dateheader? + URI?
	//public static final String Header_AuthToken = "X-cpsportal-auth-token";
}
