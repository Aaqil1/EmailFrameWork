package com.cantor.cpstools.sqlrunner;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import com.cantor.cpstools.sqlrunner.datasource.DataSourceMetaData;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Data @Builder @Slf4j
public class ViewMetaData {
	
	@Setter(AccessLevel.NONE) private String id;

	@Setter(AccessLevel.NONE) private DataSourceMetaData viewDataSource;
	
	@Setter(AccessLevel.NONE) private String[] viewQueries; 
	
	@Getter(AccessLevel.NONE) @Setter(AccessLevel.NONE) private String viewQueryRawSQL;

	@Builder.Default private String viewTitle = "";
	
	@Setter(AccessLevel.NONE) private String outputFormat;

	@Setter(AccessLevel.NONE) private String outputGrouping;
	
	@Setter(AccessLevel.NONE) private boolean hideEmptyOutput;
	
	@Setter(AccessLevel.NONE) private String multyRs;
	
	@Setter(AccessLevel.NONE) private String processHeaders;
	
	@Setter(AccessLevel.NONE) private String headerColumnName;
	
	private static final Pattern delimP = Pattern.compile("^\\s*(--)?\\s*delimiter\\s*=?\\s*([^\\s]+)+\\s*.*$",	Pattern.CASE_INSENSITIVE);
	private static final String DEFAULT_DELIMITER = ";";
	@Setter(AccessLevel.PROTECTED) @Builder.Default private String SqlQueryDelimiter = DEFAULT_DELIMITER;
	@Setter(AccessLevel.PROTECTED) @Builder.Default private boolean SqlQueryFullLineDelimiter = false;
	
	protected String[] parseQueries() throws IOException {
		log.info("======================parseQueries=================");;
		ArrayList<String> commands = new ArrayList<String>();
		
		StringBuilder command = new StringBuilder();	
		LineNumberReader lineReader = new LineNumberReader(new StringReader(viewQueryRawSQL));
		String line;
		while ((line = lineReader.readLine()) != null) {
			String trimmedLine = line.trim();
			final Matcher delimMatch = delimP.matcher(trimmedLine);
			if (trimmedLine.length() < 1) {
				log.debug("Skipping Blank line: {}", trimmedLine);
			} else if (trimmedLine.startsWith("//")) {
				log.debug("Skipping Comment line: {}", trimmedLine);
			} else if (trimmedLine.startsWith("--")) {
				log.debug("Skipping Comment line: {}", trimmedLine);
			} else if (delimMatch.matches()) {
				setSqlQueryDelimiter(delimMatch.group(2));
				setSqlQueryFullLineDelimiter(false);
			} else if (!SqlQueryFullLineDelimiter && trimmedLine.endsWith(getSqlQueryDelimiter())
					|| SqlQueryFullLineDelimiter && trimmedLine.equals(getSqlQueryDelimiter())) {
				command.append(line.substring(0, line.lastIndexOf(getSqlQueryDelimiter())));
				command.append(" ");
				commands.add(command.toString());
				log.debug("Commmand: {}",command);
				command = new StringBuilder();
			} else {
				command.append(line);
				command.append("\n");
			}
		}
		if(StringUtils.isNotEmpty(command.toString()))  {
			commands.add(command.toString());
			log.debug("Commmand: {}",command);
		} else {
			log.debug("Skipping empty command");
		}
		this.viewQueryRawSQL = "cleared";
		return commands.toArray(new String[0]);
	}
	
	public static ViewMetaDataBuilder builder() {	
		return new CustomBuilder();
	}

	/**
	 * Custom builder class to apply logic to 1 field.
	 */
	private static class CustomBuilder extends ViewMetaDataBuilder {
		@Override
		public ViewMetaData build() {
			try {
				ViewMetaData result = super.build();
				result.viewQueries = result.parseQueries();
				return result;
			} catch(Exception ex) {
				throw new RuntimeException("Caught Exception" +ex.toString(),ex);
			}
		}
	}
	
	
}	

