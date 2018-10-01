package com.cantor.cfsecured.portal.testserver.controller;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.cantor.cfsecured.portal.testserver.service.MessageGenerator;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class IndexController {

	@Autowired
	MessageGenerator mg;
	
	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("message", "Test");
		return "index";
	}

	@GetMapping("/echo1")
	public String echo(Model model) {
		return "echo";
	}
	
	// state for messanger
	@GetMapping("/messanger")
	public String messanger(Model model) {
		return "messanger";
	}
	
	@GetMapping("/fileUpload")
	public String fileUpload(Model model) {

		model.addAttribute("message", "File Upload Test");
		return "fileUpload";
	}
	
	// state for sse push component
	@GetMapping("/ssepushcomponent")
	public String serverSideEvent(Model model) {
		return "ssepushcomponent";
	}
	
	@RequestMapping(value = "/uploadFile", method = RequestMethod.POST)
	public String uploadFile(@RequestParam("file") MultipartFile[] file, Model model) {
		log.info("File {}", Arrays.toString(file));
		model.addAttribute("message", "File Uploaded");
		model.addAttribute("uploadedFiles", file);
		return "fileUploadView";
	}
}