
package com.tomato.live.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class GeminiService {

    @Value("${GEMINI_API_KEY}")
    private String apiKey;

    private final RestClient restClient;


    public GeminiService() {
        this.restClient = RestClient.create();
    }

    public String generateAnswer(String prompt) {

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

        Map<String, Object> request = Map.of(
                "contents", new Object[]{
                        Map.of(
                                "parts", new Object[]{
                                        Map.of("text", prompt)
                                }
                        )
                }
        );

        String response = restClient.post()
                .uri(url)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

        try {
            JsonNode jsonResponse = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readTree(response);

            JsonNode textNode = jsonResponse.at(
                    "/candidates/0/content/parts/0/text");

            if (textNode.isMissingNode()) {
                throw new RuntimeException("Gemini returned no answer: " + response);
            }

            return textNode.asText();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response", e);
        }
    }

}
