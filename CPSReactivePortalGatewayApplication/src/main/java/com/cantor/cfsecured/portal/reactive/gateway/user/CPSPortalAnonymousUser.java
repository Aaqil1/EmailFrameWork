package com.cantor.cfsecured.portal.reactive.gateway.user;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
/** this is a bit of a hack since spring-security 5 for reactive apps
 * doesnt work for anon auth.  
 * 
 * @author eg71525
 *
 */
public class CPSPortalAnonymousUser implements UserDetails {
	private static final long serialVersionUID = -598009779935723007L;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.singleton(new SimpleGrantedAuthority("ANONYMOUS"));
	}

	@Override
	public String getPassword() {
		return UUID.randomUUID().toString();
	}

	@Override
	public String getUsername() {
		return "anonymous";
	}

	@Override
	public boolean isAccountNonExpired() {
		return false;
	}

	@Override
	public boolean isAccountNonLocked() {
		return false;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return false;
	}

	@Override
	public boolean isEnabled() {
		return false;
	}

}
