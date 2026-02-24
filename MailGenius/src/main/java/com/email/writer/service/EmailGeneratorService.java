package com.email.writer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.email.writer.DTO.EmailRequestDTO;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailGeneratorService {
	
	private final WebClient webClient;
	private final String apiKey;
	

	public EmailGeneratorService(WebClient.Builder webClientBuilder,
			@Value("${gemini.api.key}") String apiKey,
			@Value("${gemini.api.url}") String baseUrl)
	{
		
		this.webClient = webClientBuilder.baseUrl(baseUrl).build();
		this.apiKey = apiKey;
	}

	public String generateEmailReply(EmailRequestDTO request) {
		// build prompt
		String prompt=buildPrompt(request);
		
		// prepare raw JSON body
		String requestBody=String.format("""
				{
    "contents": [
      {
        "parts": [
          {
            "text": "%s"
          }
        ]
      }
    ]
  }""",prompt);
				
			
		// send request
		
		String response=webClient.post()
				.uri(UriBuilder->UriBuilder
						.path("/v1beta/models/gemini-3-flash-preview:generateContent")
						.build())
				.header("x-goog-api-key", apiKey)
				.header("content-Type", "application/json")	
				.bodyValue(requestBody)
				.retrieve()
				.bodyToMono(String.class)
				.block();
		// extract response
		return extractResponseContent(response);
	}

	private String extractResponseContent(String response) {
		ObjectMapper mapper=new ObjectMapper();
		JsonNode root=mapper.readTree(response);
		return root.path("candidates")
		.get(0)
		.path("content")
		.path("parts")
		.get(0)
		.path("text")
		.asText();
	}

	private String buildPrompt(EmailRequestDTO request) {
		StringBuilder prompt=new StringBuilder();
	    prompt.append("Generate a professional email reply for the following email:");
	    if(request.getTone()!=null && !request.getTone().isEmpty())
	    {
	    	prompt.append("Use a ").append(request.getTone()).append("tone");
	    }
	    prompt.append("Original Email: \n").append(request.getEmailContent());
	    return prompt.toString();
	}

}
