package com.chat.ai;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OllamaFallbackClient {

    private final RestTemplate rest = new RestTemplate();

    @Value("${ollama.nodes}")
    private String nodes;

    @Value("${ollama.models}")
    private String models;

    @SuppressWarnings("unchecked")
    public String call(String prompt) {

        List<String> nodeList = Arrays.asList(nodes.split(","));
        List<String> modelList = Arrays.asList(models.split(","));

        for (String node : nodeList) {
            for (String model : modelList) {

                try {
                    System.out.println("🤖 Trying Ollama node: " + node + " | model: " + model);

                    Map<String, Object> body = new HashMap<>();
                    body.put("model", model.trim());
                    body.put("prompt", prompt);
                    body.put("stream", false); // ✅ DO NOT force JSON

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);

                    HttpEntity<Map<String, Object>> entity =
                            new HttpEntity<>(body, headers);

                    ResponseEntity<Map> response =
                            rest.postForEntity(
                                node + "/api/generate",
                                entity,
                                Map.class
                            );

                    if (response.getStatusCode() != HttpStatus.OK) {
                        continue;
                    }
                                                                                                                                                    
                               
                    Map<?, ?> responseBody = response.getBody();
                    if (responseBody == null || !responseBody.containsKey("response")) {
                        continue;
                    }

                    String output = responseBody.get("response").toString().trim();

                    if (!output.isEmpty()) {
                        System.out.println("✅ Ollama success: " + node + " | " + model);
                        return output;
                    }

                } catch (Exception e) {
                    System.out.println("❌ Ollama failed: " + node + " | " + model);
                    System.out.println("   Reason: " + e.getMessage());
                }
            }
        }

        System.out.println("🚨 All Ollama nodes failed");
        return "";
    }
}