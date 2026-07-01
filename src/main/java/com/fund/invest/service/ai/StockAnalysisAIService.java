package com.fund.invest.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fund.invest.config.properties.AiProperties;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class StockAnalysisAIService {
    private final RestTemplate restTemplate;
    private final AiProperties aiProperties;

    public StockAnalysisAIService(RestTemplate restTemplate, AiProperties aiProperties) {
        this.restTemplate = restTemplate;
        this.aiProperties = aiProperties;
    }

    @Cacheable(value = "resultAnalysisStrategy", unless = "#result == null")
    public String analyzeStock(String promptAnalysis) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(aiProperties.apiKey());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = Map.of(
                "model", aiProperties.model(),
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", promptAnalysis
                        )
                )
        );

        JsonNode response = restTemplate.postForObject(
                aiProperties.baseUrl(),
                new HttpEntity<>(requestBody, headers),
                JsonNode.class
        );

        if (response == null || response.path("choices").isEmpty()) {
            throw new IllegalStateException("DeepSeek response does not contain choices");
        }

        String content = response.path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asText(null);

        if (content == null) {
            throw new IllegalStateException("DeepSeek response does not contain message content");
        }

        return content;
    }
}