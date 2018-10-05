package com.cantor.cfsecured.portal.reactive.gateway.utils;

public class CPSPortalUtils {

	public static String stripNonAscii(String str) {
		if( str == null)
			return null;
		return str.replaceAll("[^\\p{ASCII}]", "").trim();
	}
	
}
