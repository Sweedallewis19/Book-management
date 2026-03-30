package com.example.library.controller;

import com.example.library.dto.ExternalBookResponseDTO;
import com.example.library.service.ExternalBookService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/external-books")
@Validated
public class ExternalBookController {

    private final ExternalBookService externalBookService;

    public ExternalBookController(ExternalBookService externalBookService) {
        this.externalBookService = externalBookService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<ExternalBookResponseDTO>> searchBooks(
            @RequestParam @NotBlank(message = "Query must not be empty") String query,
            @RequestParam(required = false) Integer limit) {
        
        List<ExternalBookResponseDTO> books = externalBookService.searchExternalBooks(query, limit);
        return ResponseEntity.ok(books);
    }
}
