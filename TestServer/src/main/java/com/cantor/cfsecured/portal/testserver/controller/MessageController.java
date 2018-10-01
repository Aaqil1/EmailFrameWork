package com.cantor.cfsecured.portal.testserver.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.util.HtmlUtils;

import com.cantor.cfsecured.portal.testserver.model.MessageObject;
import com.cantor.cfsecured.portal.testserver.model.Person;
import com.cantor.cfsecured.portal.testserver.service.MessageGenerator;

  
/*
 * if a message is sent to destination "/chat", then the greeting() method is called.
 * The return value is broadcast to all subscribers to "/topic/greetings" 
*/
@Controller
public class MessageController {
	
	@MessageMapping("/chat")
	@SendTo("/topic/greeting")
	public MessageObject greeting(Person person) throws Exception {
		MessageObject mo = new MessageObject();
		mo.setContent("Hello, " + HtmlUtils.htmlEscape(person.getName()) + "!");
		return mo;
	}
}
