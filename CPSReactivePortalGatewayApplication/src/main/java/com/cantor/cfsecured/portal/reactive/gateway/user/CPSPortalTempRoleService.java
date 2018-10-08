package com.cantor.cfsecured.portal.reactive.gateway.user;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CPSPortalTempRoleService {

	private static final String userQuery = "SELECT role_name FROM user_role_mapping where  lower(user_account_name) = ? OR user_account_name = '*'";
	private static final String ADGroupQuery = "SELECT role_name FROM user_ad_group_role_mapping where ad_group_name IN (:grps)";
	
	@Autowired
	@Qualifier("PortalProxyJdbcTemplate")
	protected JdbcTemplate jdbcTemplate;

	public Collection<? extends GrantedAuthority> loadUserAuthoritiesFromDB(String sAMAccountName, List<GrantedAuthority> authoritiesFromActiveDirectory) {
		List<GrantedAuthority> dbAuth = new ArrayList<GrantedAuthority>();
		log.info("TEMPORARY - Loading role mappings for user {}",sAMAccountName);
		
		// direct role mappings for the userid (or '*')
		List<String> roles = jdbcTemplate.queryForList(userQuery, new String[] { StringUtils.lowerCase(sAMAccountName) }, String.class );
		for(String r : roles ) {
			dbAuth.add(new SimpleGrantedAuthority(r));
		}

		// mapping AD group to a role in our system.  cheesy but will be useful if the time comes.
		Set<String> adGrps = authoritiesFromActiveDirectory.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("grps", adGrps);
		List<String> mappedR = (new NamedParameterJdbcTemplate(jdbcTemplate)).queryForList(ADGroupQuery, parameters, String.class);
		for(String r : mappedR ) {
			dbAuth.add(new SimpleGrantedAuthority(r));
		}
		
		return dbAuth;
	}

}
