package com.example.library.client;

import com.example.library.config.OpenLibraryConfig;
import com.example.library.dto.OpenLibrarySearchResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Duration;

@Component
public class OpenLibraryClient {

    private static final Logger logger = LoggerFactory.getLogger(OpenLibraryClient.class);

    private final WebClient webClient;
    private final OpenLibraryConfig config;
    private final ObjectMapper objectMapper;

    public OpenLibraryClient(WebClient openLibraryWebClient, OpenLibraryConfig config) {
        this.webClient = openLibraryWebClient;
        this.config = config;
        this.objectMapper = new ObjectMapper();
    }

    public OpenLibrarySearchResponseDTO searchBooks(String query, int limit) {
        logger.info("Searching OpenLibrary for: '{}', limit: {}", query, limit);

        try {
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(config.getSearchPath())
                            .queryParam("q", query)
                            .queryParam("limit", limit)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response == null || response.isEmpty()) {
                logger.warn("Empty response from OpenLibrary API");
                return null;
            }

            return objectMapper.readValue(response, OpenLibrarySearchResponseDTO.class);

        } catch (Exception e) {
            logger.error("Failed to fetch books: {}", e.getMessage());
        }
        
        return null;
    }
}
