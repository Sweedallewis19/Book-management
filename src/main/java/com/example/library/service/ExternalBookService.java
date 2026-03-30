package com.example.library.service;

import com.example.library.client.OpenLibraryClient;
import com.example.library.config.OpenLibraryConfig;
import com.example.library.dto.ExternalBookResponseDTO;
import com.example.library.dto.OpenLibraryDocDTO;
import com.example.library.dto.OpenLibrarySearchResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExternalBookService {

    private static final Logger logger = LoggerFactory.getLogger(ExternalBookService.class);

    private final OpenLibraryClient openLibraryClient;
    private final OpenLibraryConfig openLibraryConfig;

    public ExternalBookService(OpenLibraryClient openLibraryClient, OpenLibraryConfig openLibraryConfig) {
        this.openLibraryClient = openLibraryClient;
        this.openLibraryConfig = openLibraryConfig;
    }

    public List<ExternalBookResponseDTO> searchExternalBooks(String query, Integer limit) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Query must not be empty");
        }

        int effectiveLimit = (limit == null) 
                ? openLibraryConfig.getDefaultLimit() 
                : Math.min(limit, openLibraryConfig.getMaxLimit());

        logger.info("Searching external books - query: '{}', limit: {}", query, effectiveLimit);

        OpenLibrarySearchResponseDTO response = openLibraryClient.searchBooks(query, effectiveLimit);

        if (response == null || response.getDocs() == null) {
            logger.warn("Empty response from OpenLibrary API for query: '{}'", query);
            return Collections.emptyList();
        }

        return response.getDocs().stream()
                .map(this::mapToExternalBookResponse)
                .collect(Collectors.toList());
    }

    private ExternalBookResponseDTO mapToExternalBookResponse(OpenLibraryDocDTO doc) {
        String authorName = (doc.getAuthorName() != null && !doc.getAuthorName().isEmpty())
                ? String.join(", ", doc.getAuthorName())
                : "Unknown";

        return new ExternalBookResponseDTO(
                doc.getTitle(),
                authorName,
                doc.getFirstPublishYear()
        );
    }
}
