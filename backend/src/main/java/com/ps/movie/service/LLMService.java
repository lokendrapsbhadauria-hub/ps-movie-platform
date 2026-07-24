package com.ps.movie.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ps.movie.config.LLMConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class LLMService {

    private final LLMConfig llmConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String SYSTEM_PROMPT = """
        You are a movie search parser. Given a user's natural language query about movies, extract search parameters and return ONLY a JSON object with these fields (all optional):
        {
          "genre": "string or null",
          "language": "string or null",
          "title": "string or null (fuzzy movie title match)",
          "director": "string or null",
          "date": "YYYY-MM-DD or null (relative: today, tomorrow, etc resolved to actual date)",
          "city": "string or null"
        }
        Rules:
        - Resolve relative dates (today, tomorrow, this weekend) to actual YYYY-MM-DD dates
        - If user says "funny" or "comedy", set genre to "Comedy"
        - If user says "scary" or "horror", set genre to "Horror"
        - If user says "action", set genre to "Action"
        - If user says "sci-fi" or "space", set genre to "Sci-Fi"
        - If user says "drama" or "emotional", set genre to "Drama"
        - Return ONLY the JSON object, no explanation
        """;

    public boolean isConfigured() {
        return llmConfig.getApiKey() != null && !llmConfig.getApiKey().isBlank();
    }

    public Map<String, Object> parseSearchQuery(String query) {
        if (!isConfigured()) {
            return fallbackParse(query);
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(llmConfig.getApiKey());

            List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", query)
            );

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", llmConfig.getModel());
            body.put("messages", messages);
            body.put("temperature", 0.1);
            body.put("max_tokens", 200);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                llmConfig.getApiUrl(), HttpMethod.POST, request, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").get(0).path("message").path("content").asText().trim();

            if (content.startsWith("```")) {
                content = content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            }

            return objectMapper.readValue(content, Map.class);
        } catch (Exception e) {
            log.warn("LLM parse failed, falling back to keyword search: {}", e.getMessage());
            return fallbackParse(query);
        }
    }

    private Map<String, Object> fallbackParse(String query) {
        Map<String, Object> params = new HashMap<>();
        String lower = query.toLowerCase();

        if (lower.contains("comedy") || lower.contains("funny") || lower.contains("laugh")) params.put("genre", "Comedy");
        else if (lower.contains("horror") || lower.contains("scary") || lower.contains("spooky")) params.put("genre", "Horror");
        else if (lower.contains("action")) params.put("genre", "Action");
        else if (lower.contains("sci-fi") || lower.contains("space") || lower.contains("alien")) params.put("genre", "Sci-Fi");
        else if (lower.contains("drama") || lower.contains("emotional")) params.put("genre", "Drama");
        else params.put("genre", null);

        if (lower.contains("hindi")) params.put("language", "Hindi");
        else if (lower.contains("english")) params.put("language", "English");
        else if (lower.contains("telugu")) params.put("language", "Telugu");
        else if (lower.contains("tamil")) params.put("language", "Tamil");
        else if (lower.contains("marathi")) params.put("language", "Marathi");
        else params.put("language", null);

        params.put("title", null);
        params.put("director", null);
        params.put("date", null);
        params.put("city", null);

        return params;
    }
}
