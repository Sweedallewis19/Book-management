package com.example.library.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibrarySearchResponseDTO {
    private int numFound;
    private List<OpenLibraryDocDTO> docs;
}
