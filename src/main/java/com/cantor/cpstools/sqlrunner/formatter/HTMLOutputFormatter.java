package com.cantor.cpstools.sqlrunner.formatter;

import java.io.OutputStreamWriter;
import java.io.Writer;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.cantor.cpstools.sqlrunner.ViewExecution;
import com.cantor.cpstools.sqlrunner.ViewMetaData;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HTMLOutputFormatter implements OutputFormatter {

	// oh my god
	// @formatter:off
	private static final String HardCodedSyles = "body {\r\n" + 
			"  font-family: \"Arial\";\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"table {\r\n" + 
			"  border: 1px solid #ccc;\r\n" + 
			"  border-collapse: collapse;\r\n" + 
			"  margin: 0;\r\n" + 
			"  padding: 0;\r\n" + 
			"  table-layout: fixed;\r\n" + 
			"  font-size: 11px;\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"table caption {\r\n" + 
			"  font-size: 1.5em;\r\n" + 
			"  margin: .5em 0 .75em;\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"table tr {\r\n" + 
			"  background-color: #f8f8f8;\r\n" + 
			"  border: 1px solid #ddd;\r\n" + 
			"  padding: .125em;\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"table td {\r\n" + 
			"  padding: .25em;\r\n" + 
			"  border: 1px solid #ddd;\r\n" + 
			"  white-space: nowrap;\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"table th {\r\n" + 
			"  padding: .25em;\r\n" + 
			"  border: 1px solid #ddd;\r\n" + 
			"  word-wrap: break-word;\r\n" + 
			"  text-align: center;\r\n" + 
			"  background-color: #c0dbfe;\r\n" + 
			"}\r\n" + 
			"\r\n" + 
			"tr:nth-child(odd) {background-color: #f2f2f2;}\r\n" + 
			"";
	// @formatter:on

	
	/* Responsive shit.
	 * + "@media screen and (max-width: 600px) {\r\n" + "  table {\r\n" +
	 * "    border: 0;\r\n" + "  }\r\n" + "\r\n" + "  table caption {\r\n" +
	 * "    font-size: 1.3em;\r\n" + "  }\r\n" + "\r\n" + "  table thead {\r\n" +
	 * "    border: none;\r\n" + "    clip: rect(0 0 0 0);\r\n" +
	 * "    height: 1px;\r\n" + "    margin: -1px;\r\n" +
	 * "    overflow: hidden;\r\n" + "    padding: 0;\r\n" +
	 * "    position: absolute;\r\n" + "    width: 1px;\r\n" + "  }\r\n" + "  \r\n"
	 * + "  table tr {\r\n" + "    border-bottom: 2px solid  #0000cc;\r\n" +
	 * "    display: block;\r\n" + "  }\r\n" + "  \r\n" + "  table td {\r\n" +
	 * "    border-bottom: 1px solid #ddd;\r\n" + "    display: block;\r\n" +
	 * "    text-align: right;\r\n" + "  }\r\n" + "  \r\n" +
	 * "  table td:before {\r\n" + "    content: attr(data-label);\r\n" +
	 * "    font-weight: bold;\r\n" + "    text-transform: uppercase;\r\n" +
	 * "    float: left;\r\n" + "  }\r\n" + "\r\n" + "  table td:last-child {\r\n" +
	 * "    border-bottom: 0;\r\n" + "  }\r\n" + "}";
	 */

	private ViewOutput out;
	private Writer wOut;

	@SuppressWarnings("unused")
	private HTMLOutputFormatter() {
	};

	public HTMLOutputFormatter(ViewOutput out) {
		this.out = out;
		this.wOut = new OutputStreamWriter(out.getOutputStream());
	}

	@Override
	public void init(ViewExecution ve) throws Exception {
		wOut.write("<html><head>\n");
		wOut.write("<style>\n");
		wOut.write(HardCodedSyles);
		wOut.write("</style>\n");
		wOut.write("</head><body>");
	}
	
	@Override
	public void processResults(ResultSet rs, ViewExecution ve, ViewMetaData vmd) throws Exception {
		log.info("Processing results for {}, {}, {}",vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
		if (StringUtils.isNotEmpty( vmd.getViewTitle())) {
			wOut.write("<h3>");
			wOut.write(vmd.getViewTitle());
			wOut.write("</h3>");
		}
		wOut.write("<table>");
		wOut.write("<thead>");
		wOut.write("<tr>");

		ResultSetMetaData md = rs.getMetaData();
		
		int cols = md.getColumnCount();
		for (int i = 1; i <= cols; i++) {
			String name = md.getColumnLabel(i);
			if(StringUtils.equals(dataColumnWithFormatData, name)) {
				continue;
			} else {
				wOut.write("<th scope=\"col\">");
				wOut.write(name);
				wOut.write("</th>");
			}
		}
		wOut.write("</tr>\n");
		wOut.write("</thead>");
		wOut.write("<tbody>");
		while (rs.next()) {
			
			String tr_format = "";
			
			StringBuilder sb = new StringBuilder();
			for (int i = 1; i <= cols; i++) {
				String name = md.getColumnLabel(i);
				String value = getColumnValueAsString(rs,i);
				if(StringUtils.equals(dataColumnWithFormatData, name)) {
					tr_format = value; 
				} else {
					sb.append("<td data-label=\"").append(name).append("\">");
					sb.append(Objects.toString(StringUtils.stripToNull(value), "&nbsp;"));
					sb.append("</td>");
				}
			}
			sb.append("</tr>\n");

			wOut.write("<tr "+tr_format+">");
			wOut.write(sb.toString());
			
			out.incrementResultCount();
		}
		wOut.write("</tbody>");
		wOut.write("</table>");
		wOut.write("<p>&nbsp;</p>\n");
	}

	@Override
	public void outputEmptyMessage(ViewExecution ve, ViewMetaData vmd) throws Exception {
		log.info("Logging EMPTY results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());

		wOut.write("<p><b>No data for query <u>");
		if (StringUtils.isNotEmpty( vmd.getViewTitle())) {
			wOut.write(vmd.getViewTitle());
		}
		wOut.write("</u></b></p>\n");
	}

	
	@Override
	public void close(ViewExecution ve) throws Exception {
		wOut.write("</body></html>");
		wOut.flush();
		wOut.close();
	}

}
