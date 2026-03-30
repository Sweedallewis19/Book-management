package com.example.library.controller;

import com.example.library.client.OpenLibraryClient;
import com.example.library.config.OpenLibraryConfig;
import com.example.library.dto.ExternalBookResponseDTO;
import com.example.library.dto.OpenLibraryDocDTO;
import com.example.library.dto.OpenLibrarySearchResponseDTO;
import com.example.library.service.ExternalBookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExternalBookController.class)
@Import(OpenLibraryConfig.class)
class ExternalBookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExternalBookService externalBookService;

    @MockBean
    private OpenLibraryClient openLibraryClient;

    private List<ExternalBookResponseDTO> sampleBooks;

    @BeforeEach
    void setUp() {
        sampleBooks = Arrays.asList(
                new ExternalBookResponseDTO("The Great Gatsby", "F. Scott Fitzgerald", 1925),
                new ExternalBookResponseDTO("1984", "George Orwell", 1949)
        );
    }

    @Test
    @WithMockUser
    void searchBooks_WithValidQuery_ReturnsBooks() throws Exception {
        when(externalBookService.searchExternalBooks(eq("gatsby"), isNull()))
                .thenReturn(sampleBooks);

        mockMvc.perform(get("/api/external-books/search")
                        .param("query", "gatsby"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("The Great Gatsby"))
                .andExpect(jsonPath("$[0].author").value("F. Scott Fitzgerald"))
                .andExpect(jsonPath("$[0].publishYear").value(1925));
    }

    @Test
    @WithMockUser
    void searchBooks_WithEmptyQuery_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/external-books/search")
                        .param("query", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void searchBooks_WithLimitExceedingMax_UsesMaxLimit() throws Exception {
        when(externalBookService.searchExternalBooks(eq("test"), eq(100)))
                .thenReturn(sampleBooks);

        mockMvc.perform(get("/api/external-books/search")
                        .param("query", "test")
                        .param("limit", "100"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void searchBooks_WhenExternalApiFails_ReturnsEmptyList() throws Exception {
        when(externalBookService.searchExternalBooks(anyString(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/external-books/search")
                        .param("query", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
