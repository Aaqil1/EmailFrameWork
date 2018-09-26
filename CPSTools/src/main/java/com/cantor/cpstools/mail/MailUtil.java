package com.cantor.cpstools.mail;

import java.util.List;
import java.util.Properties;

import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import lombok.Builder;
import lombok.Getter;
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
	    //mailSender.setHost("localhost");
	    mailSender.setHost(System.getProperty("MailUtil.server","tbcfsapp-vp2"));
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
    		String from,
    		String to,
    		String cc,
    		String bcc,
    		String subject, 
    		String htmlbody,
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
        		     message.setFrom(from);
        		     if( StringUtils.isNotEmpty(to)) {
        		    	 message.setTo(InternetAddress.parse(to));
        		     }
        		     if( StringUtils.isNotEmpty(cc)) {
        		    	 message.setCc(InternetAddress.parse(cc));
        		     }
        		     if( StringUtils.isNotEmpty(bcc)) {
        		    	 message.setBcc(InternetAddress.parse(bcc));
        		     }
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
