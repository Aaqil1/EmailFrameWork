package com.cantor.cfsecured.portal.reactive.gateway.ldap;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CantorActiveDirectoryConfiguration {

	// use this to auto-detect the LDAP servers for an AD domain
	@Value("${cantorADldap.ad-domain-fqdn:#{null}}")
	@Getter()
	private String ADDomainName;

	@Value("${cantorADldap.ad-domain-use-global-catalog:#{true}}")
	private boolean useGlobalCatalog;

	// hard-code a set of servers.
	@Value("${cantorADldap.urls:#{null}}")
	private String[] ldapURLs;

	// typically null/blank for cross-forest searches in AD.
	@Value("${cantorADldap.basedn}")
	@Getter()
	private String baseDN;

	@Getter()
	private String fullLdapURL;
	
	@PostConstruct
	public void initialize() {
		if (!StringUtils.isEmpty(ADDomainName)) {
			String[] autoDiscoveredURLs = nsLookup(ADDomainName);
			if(autoDiscoveredURLs != null && autoDiscoveredURLs.length>0) {
				ldapURLs = autoDiscoveredURLs;
			}
		}
		fullLdapURL = StringUtils.join(ldapURLs, ' ');
		log.info("Using LDAP URL: {}", fullLdapURL);
	}

	// auto-discover servers for the domain by using DNS
	private String[] nsLookup(String argDomain) {
		try {
			log.info("Discovering LDAP servers for {} by querying DNS",argDomain);
			Hashtable<Object, Object> env = new Hashtable<Object, Object>();
			env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
			env.put("java.naming.provider.url", "dns:");
			DirContext ctx = new InitialDirContext(env);
			Attributes attributes = ctx.getAttributes(String.format("_ldap._tcp.%s", argDomain),
					new String[] { "srv" });
			// try thrice to get the KDC servers before throwing error
			for (int i = 0; i < 3; i++) {
				log.info("DNS Query attempt #{}",i);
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
			throw new RuntimeException("Unable to auto-discover LDAP == No SRV attribute for the domain " + argDomain);
		} catch (Exception exp) {
			log.error(exp.toString(), exp);
			throw new RuntimeException(exp);
		}
	}
}
