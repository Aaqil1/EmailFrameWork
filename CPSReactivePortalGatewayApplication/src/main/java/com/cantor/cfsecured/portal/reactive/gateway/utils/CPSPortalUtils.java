package com.cantor.cfsecured.portal.reactive.gateway.utils;

import lombok.NonNull;

public class CPSPortalUtils {

	public static String stripNonAscii(@NonNull String str) {
		return str.replaceAll("[^\\p{ASCII}]", "").trim();
	}
	
}
