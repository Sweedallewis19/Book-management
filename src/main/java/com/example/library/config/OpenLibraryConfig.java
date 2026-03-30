package com.example.library.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "openlibrary")
public class OpenLibraryConfig {
    private String baseUrl;
    private String searchPath;
    private int defaultLimit;
    private int maxLimit;
}
