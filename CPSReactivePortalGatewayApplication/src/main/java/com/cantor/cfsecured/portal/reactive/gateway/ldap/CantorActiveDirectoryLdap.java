package com.cantor.cfsecured.portal.reactive.gateway.ldap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.pool2.factory.PoolConfig;
import org.springframework.ldap.pool2.factory.PooledContextSource;
import org.springframework.ldap.pool2.validation.DefaultDirContextValidator;
import org.springframework.stereotype.Component;

@Component
public class CantorActiveDirectoryLdap {

	@Autowired
	CantorActiveDirectoryConfiguration adConfig;
	
	@Bean("CADADLdapTemplate")
	public LdapTemplate CADldapTemplate(@Qualifier("CADADLdapContextSource") ContextSource contextSource) {
		LdapTemplate l = new LdapTemplate(contextSource);
		l.setIgnorePartialResultException(true); // ignore referrals for AD. Required!
		return l;
	}
	
	@Bean("RawCADADLdapContextSource")
	protected LdapContextSource CADcontextSource() {
		LdapContextSource contextSource = new LdapContextSource();

		contextSource.setUrls(adConfig.getUrls());
		contextSource.setBase(adConfig.getBase_dn());
		contextSource.setUserDn(adConfig.getLdap_userid());
		contextSource.setPassword(adConfig.getLdap_user_password());

		return contextSource;
	}

	@Bean("CADADLdapContextSource")
	protected PooledContextSource pooledCADcontextSource(
			@Qualifier("RawCADADLdapContextSource") ContextSource contextSource) {
		PoolConfig pc = new PoolConfig();
		pc.setTestOnBorrow(true);
		pc.setTestWhileIdle(true);
		pc.setMinIdlePerKey(1);
		pc.setMaxTotal(10);

		PooledContextSource ps = new PooledContextSource(pc);
		ps.setDirContextValidator(new DefaultDirContextValidator());
		ps.setContextSource(contextSource);
		return ps;
	}

}
