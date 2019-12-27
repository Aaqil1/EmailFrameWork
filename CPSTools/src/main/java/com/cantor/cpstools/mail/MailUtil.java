package com.cantor.cpstools.mail;

import java.util.List;
import java.util.Properties;

import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class MailUtil {
	
	@Builder
	public class MailAttachment {
		@Getter	String filename;
		@Getter InputStreamSource inputStreamSource;
	}
	
	public JavaMailSender getJavaMailSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		String defaultMailhost = "localhost"; // better on linux servers as they will have smarter local configs
	    if( SystemUtils.IS_OS_WINDOWS ) {
	    	defaultMailhost = "mailhost.na.ad.espeed.com";
	    }
	    mailSender.setHost(System.getProperty("MailUtil.server",defaultMailhost));
	    mailSender.setPort(Integer.parseInt(System.getProperty("MailUtil.server-port", "25")));
	     
	    Properties props = mailSender.getJavaMailProperties();
	    props.put("mail.transport.protocol", "smtp");
	    props.put("mail.debug", Boolean.parseBoolean(System.getProperty("MailUtil.debug", "false")));
	
	    return mailSender;
	}
	
	public void sendPlaintextMessage( String from,
    		String to, 
    		String subject, 
    		String body,
    		List<MailAttachment> attachments
    		) {
		String htmlBody = "<html><body><pre>" + body + "</pre></body></html>"; 
		
		sendHTMLMessage(from,to,null,null,subject,htmlBody,attachments); 
	}
	
    public void sendHTMLMessage(
    		@NonNull String from,
    		String to,
    		String cc,
    		String bcc,
    		@NonNull String subject, 
    		@NonNull String htmlbody,
    		List<MailAttachment> attachments
    		) {
        
    	log.info("Sending email...");
    	log.info("From <{}>",from);
    	log.info("To <{}>",to);
    	log.info("Cc <{}>",cc);
    	log.info("Bcc <{}>",bcc);
    	log.info("Subject <{}>",subject);
    	log.debug("HTML Body:\n{}\n",htmlbody);
        getJavaMailSender().send(new MimeMessagePreparator() {
        	   public void prepare(MimeMessage mimeMessage) throws MessagingException {
        		     MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        		     message.getMimeMessage().addHeader("X-Auto-Response-Suppress", "DR, NDR, RN, NRN, OOF, AutoReply");

        		     boolean hasDest = false;
        		     if( StringUtils.isNotEmpty(to)) {
        		    	 message.setTo(InternetAddress.parse(to));
        		    	 hasDest = true;
        		     }
        		     if( StringUtils.isNotEmpty(cc)) {
        		    	 message.setCc(InternetAddress.parse(cc));
        		    	 hasDest = true;
        		     }
        		     if( StringUtils.isNotEmpty(bcc)) {
        		    	 message.setBcc(InternetAddress.parse(bcc));
        		    	 hasDest = true;
        		     }
        		     if(!hasDest) {
        		    	 throw new RuntimeException("No to/cc/bcc specified! Where do you expect the mail to go?");
        		     }
        		     
        		     message.setFrom(from);
        		     message.setSubject(subject);
        		     message.setText(htmlbody, true);
        		     //message.addInline("myLogo", new ClassPathResource("img/mylogo.gif"));
        		     if( attachments != null && attachments.size() > 0 ) {
        		    	 for( MailAttachment ma : attachments ) {
        		    		 log.info("Adding attachment: {}",ma.getFilename());
        		    		 message.addAttachment(ma.getFilename(),ma.getInputStreamSource());
        		    	 }
        		     }
        		   }
        		 });     
        log.info("Completed");
    }
}
