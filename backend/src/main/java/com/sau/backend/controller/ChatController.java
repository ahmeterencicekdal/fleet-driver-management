package com.sau.backend.controller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final String OLLAMA_URL = "http://localhost:11434/api/generate";

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> payload) {
        Map<String, String> result = new HashMap<>();
        try {
            String prompt = payload.get("prompt");

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama3.2:latest"); // ollama model
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            Map<String, Object> ollamaResponse = restTemplate.postForObject(OLLAMA_URL, entity, Map.class);

            if (ollamaResponse != null && ollamaResponse.get("response") != null) {
                result.put("reply", ollamaResponse.get("response").toString());
            } else {
                result.put("reply", "Ollama boş yanıt döndü.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("reply", "Backend Hatası: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }
}