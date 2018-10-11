package com.cantor.cfsecured.portal.testserver.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.TreeMultimap;

@Controller
public class EchoController {

	@RequestMapping(value = "/echo/**", method = RequestMethod.GET)
	public StreamingResponseBody echo(HttpServletRequest request, HttpServletResponse response) {
		response.setContentType("text/html"); // @RequestMapping "produces" does not work with StreamingResponseBody
		
		response.setHeader("X-cpsportal-foobar", "HEADERTOKEN"+System.currentTimeMillis());
		Cookie cookie = new Cookie("X-cpsportal-foobar","COOKIETOKEN"+System.currentTimeMillis());
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/");
		cookie.setMaxAge(-1);
		response.addCookie(cookie);
		
		return new StreamingResponseBody() {
			@Override
			public void writeTo(OutputStream outputStream) throws IOException {
				outputStream.write("<html><body>".getBytes());

				Multimap<String, String> reqInfo = ArrayListMultimap.create();
				reqInfo.put("Method", request.getMethod());
				reqInfo.put("ServletPath", request.getServletPath());
				reqInfo.put("RequestURI", request.getRequestURI());
				reqInfo.put("QueryString", request.getQueryString());
				reqInfo.put("PathTranslated", request.getPathTranslated());
				reqInfo.put("PathInfo", request.getPathInfo());
				reqInfo.put("ContentLength", Integer.toString(request.getContentLength()));
				reqInfo.put("CharacterEncoding", request.getCharacterEncoding());

				Multimap<String, String> headers = TreeMultimap.create();
				for (String headerName : Collections.list(request.getHeaderNames())) {
					headers.put(headerName, request.getHeader(headerName));
				}

				Multimap<String, String> attrs = TreeMultimap.create();
				for (String attr : Collections.list(request.getAttributeNames())) {
					attrs.put(attr, Objects.toString(request.getAttribute(attr), "*NullValue*"));
				}

				writeMapToOutput(outputStream, "Request Info", reqInfo);
				writeMapToOutput(outputStream, "Request Parameters", request.getParameterMap());
				writeMapToOutput(outputStream, "Headers", headers);
				writeMapToOutput(outputStream, "Attributes", attrs);

				outputStream.write("</pre></body>".getBytes());
			}

			protected void writeMapToOutput(OutputStream outputStream, String name, Map<String, String[]> map)
					throws IOException {
				Multimap<String, String> multiMap = ArrayListMultimap.create();
				if (map.size() > 0) {
					for (String key : map.keySet()) {
						List<String> v = Arrays.asList(map.get(key));
						multiMap.putAll(key, v);
					}
				}

				writeMapToOutput(outputStream, name, multiMap);
			}

			protected void writeMapToOutput(OutputStream outputStream, String name, Multimap<String, String> map)
					throws IOException {
				if (map.size() > 0) {
					outputStream.write("<p>".getBytes());
					outputStream.write(("<h2>" + name + "</h2>").getBytes());
					outputStream.write(("<table border=1>").getBytes());
					for (String key : map.keySet()) {
						Collection<String> vals = map.get(key);
						for (String val : vals) {
							String v = StringUtils.trimWhitespace(val);
							outputStream.write(("<tr><td>" + key + "</td><td>" + v + "</td></tr>").getBytes());
						}
					}
					outputStream.write(("</table>").getBytes());
				}
				outputStream.write("</p>".getBytes());
			}
		};
	}

	/*
	 * public static <K, V> Multimap<K, V> createMultiMap(Map<K, ? extends
	 * Iterable<V>> input) { Multimap<K, V> multimap = ArrayListMultimap.create();
	 * for (Map.Entry<K, ? extends Iterable<V>> entry : input.entrySet()) {
	 * multimap.putAll(entry.getKey(), entry.getValue()); } return multimap; }
	 */
}
