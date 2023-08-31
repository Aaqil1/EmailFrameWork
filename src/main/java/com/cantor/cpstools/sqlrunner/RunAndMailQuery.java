
package com.cantor.cpstools.sqlrunner;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.FileSystemResource;

import com.cantor.cpstools.mail.MailUtil;
import com.cantor.cpstools.mail.MailUtil.MailAttachment;
import com.cantor.cpstools.sqlrunner.formatter.CSVOutputFormatter;
import com.cantor.cpstools.sqlrunner.formatter.HTMLOutputFormatter;
import com.cantor.cpstools.sqlrunner.formatter.OutputFormatter;
import com.cantor.cpstools.sqlrunner.formatter.XLSXOutputFormatter;
import com.cantor.cpstools.sqlrunner.output.BasicViewOutput;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.MultimapBuilder;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RunAndMailQuery {
	
	private String configFile;

	public RunAndMailQuery(String config) {
		this.configFile = config;
	}
		
	public void run() throws Exception {
		log.info("Starting...");

		ProcessInfo pi = ProcessInfo.builder().yamlConfig(this.configFile).build();
		
		ListMultimap<String, ViewMetaData> viewsByOutput = MultimapBuilder.treeKeys().arrayListValues().build();
	
		for(ViewMetaData view: pi.getViews().values()) {
			viewsByOutput.put(view.getOutputFormat()+"----"+view.getOutputGrouping(),view);
		}
		
		List<ViewExecution> execs = new ArrayList<ViewExecution>();
		for (String o : viewsByOutput.keySet()) {
			List<ViewMetaData> views = viewsByOutput.get(o);
			String ofs = views.get(0).getOutputFormat();
			String ofg = views.get(0).getOutputGrouping();
			
			ViewOutput vo = BasicViewOutput.builder().build();
			OutputFormatter of = getFormatter(ofs,vo);
		
            log.info("Starting View Execution (group {}) (format {})", ofg, ofs);
			ViewExecution ve = ViewExecution.builder().processInfo(pi).outputFormatter(of).viewOutput(vo).outputGroup(ofg).outputFormat(ofs).build();
			ve.getViewMetaDatas().addAll(views);
			execs.add(ve);

			ve.run();
	        log.info("Ending View Execution - results {} (group {}) (format {})", ve.getViewOutput().getResultCount(), ofg, ofs);
		}
		
		int resultCount = 0;
		for(ViewExecution ve:execs) {
			resultCount += ve.getViewOutput().getResultCount();
		}
		
		String emailBody = null;
		if (pi.isMailSendEmpty()) {
			emailBody = "<html><body><pre>No Results for "+pi.getResultSetTitle()+"...</pre></body></html>";
		}
		
		if(resultCount > 0) {
			emailBody = "<html><body><pre>Please find results attached for "+pi.getResultSetTitle()+"...</pre></body></html>";
		}
		
		List<MailAttachment> attachments = new ArrayList<MailAttachment>();
		for(ViewExecution ve : execs) {
			if( StringUtils.equals(ve.getOutputGroup(),"emailbody") ) {
				if( ve.getViewOutput().getResultCount() > 0) {
					log.info("Has EMAIL BODY results...");
					emailBody = FileUtils.readFileToString(ve.getViewOutput().getViewData(), ve.getViewOutput().getViewDataEncoding());
				}
			} else {
				String filename = ve.getOutputGroup()+"."+ve.getOutputFormat();
				if( ve.getViewMetaDatas().get(0).isHideEmptyOutput() && ve.getViewOutput().getResultCount() == 0 ) {
					log.info("No results in this attachment and hide-empty is true. Skipping {}...",filename);
					continue;
				}
				long fileSize = ve.getViewOutput().getViewData().length();
				log.info("Adding email attachment {} (size: {})",filename, fileSize);
				attachments.add(MailAttachment.builder().filename(filename).inputStreamSource(new FileSystemResource(ve.getViewOutput().getViewData())).build());
			}
		}

		if( ! StringUtils.isAllEmpty(emailBody) ) {
			log.info("Sending email...");
			if (!(pi.getDisclaimer() == null)) {
				emailBody = emailBody + pi.getDisclaimer();
			}
			MailUtil.sendHTMLMessage(pi.getMailFrom(), pi.getMailTo(), pi.getMailCc(), pi.getMailBcc(), pi.getMailSubject(), emailBody, attachments);
		} else {
			log.info("Not sending email...");
		}
	}


	public static OutputFormatter getFormatter(@NonNull String formatString, @NonNull ViewOutput out) throws Exception {
		OutputFormatter formatter;
		
		switch (formatString) {
        case "xlsx":
            formatter = new XLSXOutputFormatter(out);
            break;
		case "csv":
			formatter = new CSVOutputFormatter(out);
			break;
		case "html":
			formatter = new HTMLOutputFormatter(out);
			break;
		default:
			throw new Exception(formatString + " unknown");
		}

		return formatter;
	}


	public static void main(String args[]) throws Exception {
		String config = args[0];
		(new RunAndMailQuery(config)).run();
	}
}
