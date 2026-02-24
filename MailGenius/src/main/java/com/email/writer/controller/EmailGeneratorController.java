package com.email.writer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.email.writer.DTO.EmailRequestDTO;
import com.email.writer.service.EmailGeneratorService;


@RestController
@RequestMapping("/api/email")
public class EmailGeneratorController {
	private final EmailGeneratorService service;
    @Autowired
	public EmailGeneratorController(EmailGeneratorService service) {
		super();
		this.service = service;
	}
	
    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequestDTO request)
    {
        String response	= service.generateEmailReply(request);
    	return ResponseEntity.ok(response);
    }
    
}
