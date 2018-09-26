package com.cantor.cpstools.ldap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;

import javax.naming.CommunicationException;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.security.auth.login.AccountException;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;

import org.apache.commons.lang3.StringUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ActiveDirectoryAuthenticator {

	private static final String CONTEXT_FACTORY_CLASS = "com.sun.jndi.ldap.LdapCtxFactory";

	public static void main(String[] args) {
		ActiveDirectoryAuthenticator authentication = new ActiveDirectoryAuthenticator();
		try {
			log.error("NOT WORKING");
			System.exit(1);
			boolean authResult = authentication.authenticate(args[1], args[2], args[3]);
			log.info("Authentication Result: {}", authResult);
			if( authResult ) {
				System.exit(0);
			}
			System.exit(1);
		} catch (LoginException e) {
			log.info(e.toString(), e);
		}
	}

	public ActiveDirectoryAuthenticator() {
	}

	public boolean authenticate(String username, String password) throws LoginException {
		return this.authenticate(username, password, null);
	}

	public boolean authenticate(String username, String password, String dnsDmainName) throws LoginException {
		String ldapServerUrlsForDomain[] = null;

		try {
			ldapServerUrlsForDomain = nsLookup(dnsDmainName);
		} catch (Exception e) {
			log.error(e.toString(), e);
		}
		int lastLdapUrlIndex = 0;

		if (ldapServerUrlsForDomain == null || ldapServerUrlsForDomain.length == 0) {
			throw new AccountException("Unable to find ldap servers");
		}
		if (username == null || password == null || username.trim().length() == 0 || password.trim().length() == 0) {
			throw new FailedLoginException("Username or password is empty");
		}
		int retryCount = 0;
		int currentLdapUrlIndex = lastLdapUrlIndex;
		do {
			retryCount++;
			String domainUser = username + "@" + dnsDmainName;
			String ldapServerToTry = ldapServerUrlsForDomain[currentLdapUrlIndex];

			try {
				Hashtable<Object, Object> env = new Hashtable<Object, Object>();
				env.put(Context.INITIAL_CONTEXT_FACTORY, CONTEXT_FACTORY_CLASS);
				env.put(Context.PROVIDER_URL, ldapServerToTry);
				env.put(Context.SECURITY_PRINCIPAL, domainUser + "@cad.local");
				env.put(Context.SECURITY_CREDENTIALS, password);
				DirContext ctx = new InitialDirContext(env);
				ctx.close();
				lastLdapUrlIndex = currentLdapUrlIndex;
				return true;
			} catch (CommunicationException exp) {
				log.error(exp.toString(), exp);
				// if the exception of type communication we can assume the AD is not reachable
				// hence retry can be attempted with next available AD
				if (retryCount < ldapServerUrlsForDomain.length) {
					currentLdapUrlIndex++;
					if (currentLdapUrlIndex == ldapServerUrlsForDomain.length) {
						currentLdapUrlIndex = 0;
					}
					continue;
				}
				return false;
			} catch (Throwable throwable) {
				log.error(throwable.toString(), throwable);
				return false;
			}
		} while (true);
	}

	// TODO Caching
	private static String[] nsLookup(String argDomain) throws Exception {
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
						domainServers.add(String.format("ldap://%s:%s", values[3], values[2]));
					}
					String domainServersArray[] = new String[domainServers.size()];
					domainServers.toArray(domainServersArray);
					return domainServersArray;
				}
			}
			throw new Exception("Unable to find srv attribute for the domain " + argDomain);
		} catch (NamingException exp) {
			throw new Exception("Error while performing nslookup. Root Cause: " + exp.getMessage(), exp);
		}
	}
}
