package com.cantor.cfsecured.portal.reactive.gateway.ldap;

import java.util.ArrayList;
import java.util.List;

import javax.naming.directory.SearchControls;

import org.apache.commons.lang3.BitField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.OrFilter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalUser;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

/**
 * this class simply provides utility classes to query Active Directory 1. By
 * email - this is needed since we only get emails from Okta 2. By SAM Account
 * Name (Login ID) - everything in AD is sAMAccountName based.
 * 
 * this is shitty design but is temporary. this code will be refactored and
 * moved to entitlements system soon.
 * 
 * @author EG71525
 *
 */
@Component
@Slf4j
public class LdapSearchService {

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

	@Autowired
	@Qualifier("CADADLdapTemplate")
	private LdapTemplate CADADLdapTemplate;

	public CPSPortalUser getCPSPortalUserByUserPrincipalName(@NonNull String email) {
		log.debug("Looking up user profile for {}", email);
		SearchControls sc = new SearchControls(SearchControls.SUBTREE_SCOPE, 1, 2000, null, false, false);

		// this is because some users have multiple emails 
		OrFilter filter = new OrFilter();
		filter.or(new EqualsFilter("userPrincipalName", email));
		filter.or(new EqualsFilter("mail", email));

		List<CPSPortalUser> users = CADADLdapTemplate.search("", filter.encode(), sc,
				new CPSPortalUserContextMapper(AD_ATTR_NAME_SAM_ACCOUNT_NAME));

		// only return result if there is 1 and only 1 match.
		if (users != null && users.size() == 1) {
			log.info("LDAP query {} returning {}", email, users.get(0));
			return users.get(0);
		}
		return null;

	}

	public CPSPortalUser getCPSPortalUserBySAMAccount(@NonNull String sAMAccountName) {
		log.debug("Looking up user profile for {}", sAMAccountName);
		SearchControls sc = new SearchControls(SearchControls.SUBTREE_SCOPE, 1, 2000, null, false, false);

		EqualsFilter filter = new EqualsFilter("sAMAccountName", sAMAccountName);
		List<CPSPortalUser> users = CADADLdapTemplate.search("", filter.encode(), sc,
				new CPSPortalUserContextMapper(AD_ATTR_NAME_SAM_ACCOUNT_NAME));

		// only return result if there is 1 and only 1 match.
		if (users != null && users.size() == 1) {
			log.info("LDAP query {} returning {}", sAMAccountName, users.get(0));
			return users.get(0);
		}
		return null;
	}

	private static class CPSPortalUserContextMapper implements ContextMapper<CPSPortalUser> {
		private String usernameField;

		public CPSPortalUserContextMapper(String usernameField) {
			this.usernameField = usernameField;
		}

		public CPSPortalUser mapFromContext(Object ctx) {
			DirContextAdapter context = (DirContextAdapter) ctx;

			String uac = context.getStringAttribute(AD_ATTR_NAME_USER_ACCOUNT_CONTROL);

			boolean acctEnabled = false;
			boolean acctNotLocked = false;
			boolean acctNotExpired = false;
			boolean pwNotExpired = false;
			try {
				Integer userAcctControl = Integer.parseInt(uac);
				log.debug("userAcctControl {}", userAcctControl);
				acctEnabled = !AD_AcctDisabled.isSet(userAcctControl);
				acctNotLocked = !AD_AcctLockout.isSet(userAcctControl);
				acctNotExpired = !AD_AcctExpired.isSet(userAcctControl);
				pwNotExpired = !AD_PasswordExpired.isSet(userAcctControl);
			} catch (Exception ex) {
				log.error(ex.toString(), ex);
			}

			List<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();
			if (acctEnabled && acctNotLocked && acctNotExpired) {
				// TODO
				GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
				authorities.add(authority);
			}

			// @formatter:off
			CPSPortalUser user = CPSPortalUser.builder()
					.accountNonExpired(acctNotExpired)
					.accountNonLocked(acctNotLocked)
					.credentialsNonExpired(pwNotExpired)
					.enabled(acctEnabled)
					.authorities(authorities)
					.username(context.getStringAttribute(this.usernameField))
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
	}

}
