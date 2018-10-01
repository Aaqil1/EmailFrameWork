package com.cantor.cfsecured.portal.testserver.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.cantor.cfsecured.portal.testserver.service.MessageGenerator;

@Controller
@RequestMapping(value="/sse")
public class ServerSentEventController {

	@Autowired
	private MessageGenerator mg;
	
	@GetMapping("/emit")
	public SseEmitter emit() {
		return mg.generateRandomeText();
		
	}
	
}
