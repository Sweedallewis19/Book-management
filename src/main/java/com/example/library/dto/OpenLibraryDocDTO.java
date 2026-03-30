package com.example.library.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibraryDocDTO {
    private String title;
    
    @JsonProperty("author_name")
    private List<String> authorName;
    
    @JsonProperty("first_publish_year")
    private Integer firstPublishYear;
}
