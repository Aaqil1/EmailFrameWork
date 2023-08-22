package com.cantor.cpstools.sqlrunner;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.beans.factory.config.YamlMapFactoryBean;
import org.springframework.beans.factory.config.YamlProcessor.ResolutionMethod;
import org.springframework.core.io.FileSystemResource;

import com.cantor.cpstools.sqlrunner.datasource.DataSourceMetaData;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

// there must be a better way to do this.

@Builder
@Slf4j
@ToString
@EqualsAndHashCode
public class ProcessInfo {

	// @formatter:off
	@Getter private String yamlConfig;
	@Getter private Map<String, Object> yamlConfigMap;
	@Getter private File viewBaseDir;

	@Getter @Builder.Default private String resultSetTitle = "";
	@Getter @Builder.Default private Date resultSetRuntime = new Date();
	@Getter @Builder.Default private Date resultSetDate = new Date();
	
	@Getter private String mailFrom;
	@Getter private String mailTo;
	@Getter private String mailCc;
	@Getter private String mailBcc;
	@Getter private String mailSubject;
	@Getter private boolean mailSendEmpty;
	
	@Getter private final Map<String,ViewMetaData> views = new LinkedHashMap<String,ViewMetaData>();
	private final Map<String,DataSourceMetaData> datasources = new LinkedHashMap<String,DataSourceMetaData>();
	// @formatter:on

	
	public static ProcessInfoBuilder builder() {
		return new CustomBuilder();
	}

	/**
	 * Custom builder class to apply logic to 1 field.
	 */
	private static class CustomBuilder extends ProcessInfoBuilder {
		@Override
		public ProcessInfoBuilder yamlConfigMap(Map<String, Object> map) {
			super.yamlConfigMap = map;
			return this;
		}

		@Override
		public ProcessInfo build() {
			try {
				ProcessInfo result = super.build();
				result.processYmlConfigMap();
				result.processSystemProps();
				result.processTokens();
				return result;
			} catch(Exception ex) {
				throw new RuntimeException("Caught Exception" +ex.toString(),ex);
			}
		}
	}
	
	public static Map<String, Object> loadConfig( @NonNull String configYmlFile) {
		YamlMapFactoryBean yamlMapFactoryBean = new YamlMapFactoryBean();
		yamlMapFactoryBean.setResources(new FileSystemResource(configYmlFile));
		yamlMapFactoryBean.setResolutionMethod(ResolutionMethod.FIRST_FOUND);
		return yamlMapFactoryBean.getObject();
	}

	
	// TODO - redo this as a @config and configproperties class
	@SuppressWarnings("unchecked")
	protected void processYmlConfigMap() throws Exception {
		this.viewBaseDir = (new File(this.yamlConfig)).getParentFile();
		yamlConfigMap = loadConfig(this.yamlConfig);
		
		if (yamlConfigMap != null) {
			Map<String, Object> viewConfig = (Map<String, Object>) yamlConfigMap.get("views");

			Map<String, Object> datasourcesConfig = (Map<String, Object>) yamlConfigMap.get("datasources");
			for(String dsId : datasourcesConfig.keySet() ) {
				Map<String, Object> thisConfig = (Map<String, Object>) datasourcesConfig.get(dsId);
				String jdbcDriverClass = (String) thisConfig.get("driver");
				String jdbcURL = (String) thisConfig.get("url");
				String jdbcDbUser = (String) thisConfig.get("user");
				String jdbcDbPass = (String) thisConfig.get("pass");
				
				DataSourceMetaData dsm = DataSourceMetaData.builder().id(dsId).jdbcDriverClass(jdbcDriverClass).jdbcURL(jdbcURL).jdbcDbUser(jdbcDbUser).jdbcDbPass(jdbcDbPass).build();
				log.info("LOADED Data Source: {}",dsm.toString());

				this.datasources.put(dsId, dsm);
			}

			
			for( String viewId : viewConfig.keySet() ) {
				Map<String, Object> thisViewConfig = (Map<String, Object>) viewConfig.get(viewId);
				String thisViewDatasourceId = (String) thisViewConfig.get("datasource");
				String thisViewSqlFile = (String) thisViewConfig.get("input-sql");
				String thisViewTitle = replaceTokens( (String) thisViewConfig.get("title") );
				String thisViewOutputFormat = (String) thisViewConfig.get("output-format");
				String thisViewOutputGroup = (String) thisViewConfig.get("output-group");
				boolean hideEmpty = (Boolean) thisViewConfig.get("hide-empty");
				
				String rawSql = FileUtils.readFileToString(new File(this.viewBaseDir,thisViewSqlFile), Charset.defaultCharset());
						
				DataSourceMetaData dsm = this.datasources.get(thisViewDatasourceId);
				if( dsm == null ) {
					throw new IllegalArgumentException("Data Source ID "+dsm+" not found for view "+viewId);
				}
				
				ViewMetaData v = ViewMetaData.builder().id(viewId).viewDataSource(dsm).viewQueryRawSQL(rawSql)
						.viewTitle(thisViewTitle).outputFormat(thisViewOutputFormat).hideEmptyOutput(hideEmpty)
						.outputGrouping(thisViewOutputGroup)
						.build();

				log.info("LOADED View: {}",v.toString());
				
				this.views.put(viewId,v);
			}

			Map<String, Object> mailConfig = (Map<String, Object>) yamlConfigMap.get("email");
			this.mailFrom = (String) mailConfig.get("from");
			this.mailTo = (String) mailConfig.get("to");
			this.mailCc = (String) mailConfig.get("cc");
			this.mailBcc = (String) mailConfig.get("bcc");
			this.mailSubject = (String) mailConfig.get("subject");
			this.mailSendEmpty = (Boolean) mailConfig.get("send-empty-email");
			this.resultSetTitle = (String) mailConfig.get("mail-title");
		}
	}

	protected void processSystemProps() {
		this.resultSetRuntime = parse("yyyyMMddHHmmss", System.getProperty("rs.runtime"), new Date());
		this.resultSetDate = parse("yyyyMMdd", System.getProperty("rs.rundate"), new Date());
	}

	protected static Date parse(String fmt, String val, Date defaultDate) {
		if (val == null)
			return defaultDate;
		try {
			return (new SimpleDateFormat(fmt)).parse(val);
		} catch (ParseException ex) {
			log.error(ex.toString(), ex);
			return defaultDate;
		}
	}

	
	// oh the horror
	// I forget, WTF did I do this?
	protected void processTokens() {
		for (Field f : FieldUtils.getAllFieldsList(this.getClass())) {
			if (f.getType() == String.class) {
				try {
					String val = (String) FieldUtils.readDeclaredField(this, f.getName(), true);
					log.info(f.getName() + "::" + val);// or do other stuff with it
					FieldUtils.writeDeclaredField(this, f.getName(), replaceTokens(val), true);
				} catch (IllegalAccessException iex) {
					log.error(iex.toString(), iex);
				}
			}
		}

	}

	protected String replaceTokens(String input) {
		if (input == null)
			return input;
		return input
				.replaceAll("%RUNDATETIME%",
						(new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss")).format(this.getResultSetRuntime()))
				.replaceAll("%RUNDATE%", (new SimpleDateFormat("yyyy-MMM-dd")).format(this.getResultSetRuntime()))
				.replaceAll("%RUNTIME%", (new SimpleDateFormat("HH:mm:ss")).format(this.getResultSetRuntime()))
				.replaceAll("%DATE%", (new SimpleDateFormat("HH:mm:ss")).format(this.getResultSetDate()))
				.replaceAll("%NEXTRUNDATE%", nextWorkingDay());
	}

	public String nextWorkingDay() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MMM-dd");
		Calendar c = Calendar.getInstance();
		c.setTime(this.getResultSetDate());
		c.add(Calendar.DAY_OF_YEAR, 1);

		while (!isWorkingDay(c)) {
			c.add(Calendar.DAY_OF_YEAR, 1);
		}
		return sdf.format(c.getTime());
	}

	private boolean isWorkingDay(Calendar calendar) {
		int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
		// check if it is Saturday(day=7) or Sunday(day=1)
		if ((dayOfWeek == 7) || (dayOfWeek == 1)) {
			return false;
		}
		return true;
	}
}
