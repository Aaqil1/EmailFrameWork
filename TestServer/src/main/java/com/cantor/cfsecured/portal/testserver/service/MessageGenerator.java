package com.cantor.cfsecured.portal.testserver.service;

import java.nio.charset.Charset;
import java.time.LocalTime;
import java.util.Date;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.tomcat.util.bcel.classfile.Constant;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter.SseEventBuilder;

import com.cantor.cfsecured.portal.testserver.model.Person;

@Service
public class MessageGenerator extends Thread{
	private static final int SLEEP_TIMER = 3000;
	private long counter = 0;
	public SseEmitter generateRandomeText() {
		SseEmitter emitter = new SseEmitter();
		ExecutorService sseMvcExecutor = Executors.newSingleThreadExecutor();
		// Executors
		sseMvcExecutor.execute(() -> {
			try {
				for (int i = 0; true; i++) {
					// create event builder if wanted to create definite properties
					// SseEventBuilder event = SseEmitter.event()
					// generate random uuid and add
					String generatedString = new String(UUID.randomUUID().toString());
					emitter.send("{ counter-Value:"+ counter + ",\trandomUUIDString:" + generatedString.toString() + ",\tredundantId:" + String.valueOf(i)
							+ ",\tdate:" + new Date().toString() + " }",
							MediaType.APPLICATION_JSON);
					counter++;
					Thread.sleep(SLEEP_TIMER);
				}
			} catch (Exception ex) {
				emitter.completeWithError(ex);
			}
		});
		return emitter;
	}
}
