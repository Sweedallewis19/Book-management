package com.example.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private final OpenLibraryConfig openLibraryConfig;

    public WebClientConfig(OpenLibraryConfig openLibraryConfig) {
        this.openLibraryConfig = openLibraryConfig;
    }

    @Bean
    public WebClient openLibraryWebClient() {
        return WebClient.builder()
                .baseUrl(openLibraryConfig.getBaseUrl())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
