package com.cantor.cfsecured.portal.reactive.gateway.ldap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;

import javax.naming.CommunicationException;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.DefaultDirObjectFactory;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.pool2.factory.PoolConfig;
import org.springframework.ldap.pool2.factory.PooledContextSource;
import org.springframework.ldap.pool2.validation.DefaultDirContextValidator;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@Profile("!dmzStateless")
public class CantorADLdapService {

	@Value("${cantorADldap.userId}")
	private String ldapUserId;

	@Value("${cantorADldap.userPassword}")
	private String ldapUserPassword;

	// use this to auto-detect the LDAP servers for an AD domain
	@Value("${cantorADldap.ad-domain-fqdn:#{null}}")
	private String ADDomainName;

	@Value("${cantorADldap.ad-domain-use-global-catalog:#{true}}")
	private boolean useGlobalCatalog;

	// hard-code a set of servers.
	@Value("${cantorADldap.urls:#{null}}")
	private String[] ldapURLs;

	// typically null/blank for cross-forest searches in AD.
	@Value("${cantorADldap.basedn}")
	private String baseDN;
	

	public boolean bindAsUser(String userPrincipalName, String password) {
		// Simple Authentication in AD:
		// https://msdn.microsoft.com/en-us/library/cc223499.aspx
		try {
			Hashtable<Object, Object> env = new Hashtable<Object, Object>();
			env.put(Context.SECURITY_AUTHENTICATION, "simple");
			env.put(Context.SECURITY_PRINCIPAL, userPrincipalName);
			env.put(Context.PROVIDER_URL, StringUtils.join(ldapURLs, ' '));
			env.put(Context.SECURITY_CREDENTIALS, password);
			env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
			env.put(Context.OBJECT_FACTORIES, DefaultDirObjectFactory.class.getName());
			DirContext ctx = new InitialDirContext(env);
			ctx.close();
			return true;
		} catch (CommunicationException exp) {
			log.error(exp.toString());
			return false;
		} catch (Throwable throwable) {
			log.error(throwable.toString());
			return false;
		}
	}
	
	@Bean("RawCADADLdapContextSource")
	public LdapContextSource CADcontextSource() {
		LdapContextSource contextSource = new LdapContextSource();

		if (!StringUtils.isEmpty(ADDomainName)) {
			String[] autoDiscoveredURLs = nsLookup(ADDomainName);
			if(autoDiscoveredURLs != null && autoDiscoveredURLs.length>0) {
				ldapURLs = autoDiscoveredURLs;
			}
		}

		log.info("Using LDAP URLs: {}", Arrays.toString(ldapURLs));

		contextSource.setUrls(ldapURLs);
		contextSource.setBase(baseDN);
		contextSource.setUserDn(ldapUserId);
		contextSource.setPassword(ldapUserPassword);

		return contextSource;
	}

	@Bean("CADADLdapContextSource")
	public PooledContextSource pooledCADcontextSource(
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

	@Bean("CADADLdapTemplate")
	public LdapTemplate CADldapTemplate(@Qualifier("CADADLdapContextSource") ContextSource contextSource) {
		LdapTemplate l = new LdapTemplate(contextSource);
		l.setIgnorePartialResultException(true); // ignore referrals for AD. Required!
		return l;
	}

	// auto-discover servers for the domain by using DNS
	private String[] nsLookup(String argDomain) {
		try {
			Hashtable<Object, Object> env = new Hashtable<Object, Object>();
			env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
			env.put("java.naming.provider.url", "dns:");
			DirContext ctx = new InitialDirContext(env);
			Attributes attributes = ctx.getAttributes(String.format("_ldap._tcp.%s", argDomain),
					new String[] { "srv" });
			// try thrice to get the KDC servers before throwing error
			for (int i = 0; i < 3; i++) {
				Attribute a = attributes.get("srv");
				if (a != null) {
					List<String> domainServers = new ArrayList<String>();
					NamingEnumeration<?> enumeration = a.getAll();
					while (enumeration.hasMoreElements()) {
						String srvAttr = (String) enumeration.next();
						// the value are in space separated 0) priority 1)
						// weight 2) port 3) server
						String values[] = srvAttr.toString().split(" ");
						domainServers
								.add(String.format("ldap://%s:%s", values[3], (useGlobalCatalog) ? 3268 : values[2]));
					}
					String domainServersArray[] = new String[domainServers.size()];
					domainServers.toArray(domainServersArray);
					return domainServersArray;
				}
			}
			throw new Exception("Unable to find srv attribute for the domain " + argDomain);
		} catch (Exception exp) {
			log.error(exp.toString(), exp);
		}
		return null;
	}
}
