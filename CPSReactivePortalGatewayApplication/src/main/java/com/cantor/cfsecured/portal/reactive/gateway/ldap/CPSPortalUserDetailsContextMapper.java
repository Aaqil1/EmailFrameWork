package com.cantor.cfsecured.portal.reactive.gateway.ldap;

import java.util.Collection;

import org.apache.commons.lang3.BitField;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;

import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalUser;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CPSPortalUserDetailsContextMapper implements UserDetailsContextMapper {
	
	//
	// For mapping user from LDAP
	// TEMPORARY - will be replaced with Entitlements system when ready.
	//
	
	public static final String AD_ATTR_NAME_COMMON_NAME = "cn";
	public static final String AD_ATTR_NAME_GIVEN_NAME = "givenName";
	public static final String AD_ATTR_NAME_SURNAME = "sn";

	public static final String AD_ATTR_NAME_USER_TELEPHONE = "telephoneNumber";
	public static final String AD_ATTR_NAME_USER_STREET_ADDR = "streetAddress";
	public static final String AD_ATTR_NAME_USER_WORKTITLE = "title";
	public static final String AD_ATTR_NAME_USER_COUNTRY = "c";
	public static final String AD_ATTR_NAME_USER_COMPANYNAME = "company";

	public static final String AD_ATTR_NAME_USER_EMAIL = "mail";
	public static final String AD_ATTR_NAME_SAM_ACCOUNT_TYPE = "sAMAccountType";
	public static final String AD_ATTR_NAME_SAM_ACCOUNT_NAME = "sAMAccountName";
	public static final String AD_ATTR_NAME_USER_ACCOUNT_CONTROL = "userAccountControl";
	public static final String AD_ATTR_NAME_USER_PRINCIPAL_NAME = "userPrincipalName";

	// https://support.microsoft.com/en-us/help/305144/how-to-use-the-useraccountcontrol-flags-to-manipulate-user-account-pro
	protected static final BitField AD_AcctDisabled = new BitField(0x0002);
	protected static final BitField AD_AcctLockout = new BitField(0x0010);
	protected static final BitField AD_AcctExpired = AD_AcctLockout; // AcctExpired does not seem to exist in AD
	protected static final BitField AD_PasswordExpired = new BitField(0x800000);
	
	private String usernameField;

	public CPSPortalUserDetailsContextMapper(String usernameField) {
		this.usernameField = usernameField;
	}

	@Override
	public UserDetails mapUserFromContext(DirContextOperations context, String loginUsername,
			Collection<? extends GrantedAuthority> authoritiesFromAD) {
		String username = context.getStringAttribute(this.usernameField);
		String uac = context.getStringAttribute(AD_ATTR_NAME_USER_ACCOUNT_CONTROL);

		boolean acctEnabled = false;
		boolean acctNotLocked = false;
		boolean acctNotExpired = false;
		boolean pwNotExpired = false;
		try {
			Integer userAcctControl = Integer.parseInt(uac);
			log.debug("userAcctControl {} for user {}", userAcctControl,username);
			acctEnabled = !AD_AcctDisabled.isSet(userAcctControl);
			acctNotLocked = !AD_AcctLockout.isSet(userAcctControl);
			acctNotExpired = !AD_AcctExpired.isSet(userAcctControl);
			pwNotExpired = !AD_PasswordExpired.isSet(userAcctControl);
		} catch (Exception ex) {
			log.error(ex.toString(), ex);
		}

		// @formatter:off
		CPSPortalUser user = CPSPortalUser.builder()
				.accountNonExpired(acctNotExpired)
				.accountNonLocked(acctNotLocked)
				.credentialsNonExpired(pwNotExpired)
				.enabled(acctEnabled)
				.authorities(authoritiesFromAD)
				.username(username)
				.lastName(context.getStringAttribute(AD_ATTR_NAME_SURNAME))
				.firstName(context.getStringAttribute(AD_ATTR_NAME_GIVEN_NAME))
				.fullName(context.getStringAttribute(AD_ATTR_NAME_COMMON_NAME))
				.telephoneNum(context.getStringAttribute(AD_ATTR_NAME_USER_TELEPHONE))
				.workTitle(context.getStringAttribute(AD_ATTR_NAME_USER_WORKTITLE))
				.country(context.getStringAttribute(AD_ATTR_NAME_USER_COUNTRY))
				.streetAddr(context.getStringAttribute(AD_ATTR_NAME_USER_STREET_ADDR))
				.companyName(context.getStringAttribute(AD_ATTR_NAME_USER_COMPANYNAME))
				.userPrincipalName(context.getStringAttribute(AD_ATTR_NAME_USER_PRINCIPAL_NAME))
				.emailAddress(context.getStringAttribute(AD_ATTR_NAME_USER_EMAIL)).build();
		// @formatter:on

		log.debug("Created user {}", user);
		return user;
	}

	@Override
	public void mapUserToContext(UserDetails user, DirContextAdapter ctx) {
		throw new UnsupportedOperationException("CPSPortalUserDetailsContextMapper.mapUserToContext not implemented");
	}

}

