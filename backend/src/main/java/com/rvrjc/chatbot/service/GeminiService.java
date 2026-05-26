package com.rvrjc.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Thin wrapper around the Gemini generateContent REST endpoint.
 * Accepts a system instruction, multi-turn conversation history, and the
 * latest user message; returns the model's text reply.
 */
@Slf4j
@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.chat.model:gemini-2.0-flash}")
    private String chatModel;

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * @param systemPrompt      system / persona instruction
     * @param history           prior turns in Gemini "contents" format (role + parts)
     * @param augmentedMessage  current user message, already injected with RAG context
     */
    public String generate(String systemPrompt,
                           List<Map<String, Object>> history,
                           String augmentedMessage) {
        try {
            String url = String.format(BASE_URL, chatModel, apiKey);

            List<Map<String, Object>> contents = new ArrayList<>(history);
            contents.add(Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", augmentedMessage))
            ));

            Map<String, Object> body = Map.of(
                    "system_instruction", Map.of(
                            "parts", List.of(Map.of("text", systemPrompt))),
                    "contents", contents,
                    "generationConfig", Map.of(
                            "temperature", 0.65,
                            "topK", 40,
                            "topP", 0.95,
                            "maxOutputTokens", 1024)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("candidates")
                       .get(0)
                       .path("content")
                       .path("parts")
                       .get(0)
                       .path("text")
                       .asText("I'm having trouble generating a response right now. Please try again.");

        } catch (Exception e) {
            log.error("Gemini API call failed: {}", e.getMessage());
            return "I apologize — I'm temporarily unable to connect to the AI service. "
                   + "Please try again in a moment or contact the college office directly.";
        }
    }
}
