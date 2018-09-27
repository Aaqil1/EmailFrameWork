
package com.cantor.cfsecured.portal.reactive.gateway.user;

import java.util.Collection;
import java.util.Collections;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Setter;

@Data
@Builder
public class CPSPortalUser implements UserDetails, CredentialsContainer {
	private static final long serialVersionUID = 1L;

	// TODO - should go away
	private static final PasswordEncoder pwEnc = new BCryptPasswordEncoder();
	
	// UserDetails fields
	private final Collection<? extends GrantedAuthority> authorities;
	private final String username;
	private final String userPrincipalName;
	
	@Setter(AccessLevel.NONE)
	private String password;
	
	private final boolean accountNonExpired;
	private final boolean accountNonLocked;
	private final boolean credentialsNonExpired;
	private final boolean enabled;

	// CPSPortalUser fields
	private final String fullName;
	private final String lastName;
	private final String firstName;
	private final String emailAddress;
	private final String telephoneNum;
	private final String workTitle;
	private final String country;
	private final String streetAddr;
	private final String companyName;

	//CredentialsContainer
	@Override
	public void eraseCredentials() {
		this.password = null;
	}
	
	/**
	 * Override the lombok-generated builder
	 */
	public static CPSPortalUserBuilder builder() {
		return new CustomBuilder();
	}
	
	/**
	 * Custom builder class to apply logic to 1 field.
	 */
	private static class CustomBuilder extends CPSPortalUserBuilder {
		@Override
		public CPSPortalUserBuilder username(String username) {
			// better once done on build rather in the getter
			super.username = StringUtils.lowerCase(username);
			return this;
		}

		@Override
		public CPSPortalUserBuilder authorities(Collection<? extends GrantedAuthority> authorities) {
			super.authorities = Collections.unmodifiableCollection(authorities);
			return this;
		}
	
		@Override
		public CPSPortalUserBuilder password(String password) {
			// must do on build rather than in the getter
			super.password = pwEnc.encode(password);
			return this;
		}
	}
}
