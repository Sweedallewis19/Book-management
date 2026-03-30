package com.example.library.service;

import com.example.library.client.OpenLibraryClient;
import com.example.library.config.OpenLibraryConfig;
import com.example.library.dto.ExternalBookResponseDTO;
import com.example.library.dto.OpenLibraryDocDTO;
import com.example.library.dto.OpenLibrarySearchResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalBookServiceTest {

    @Mock
    private OpenLibraryClient openLibraryClient;

    @Mock
    private OpenLibraryConfig openLibraryConfig;

    private ExternalBookService externalBookService;

    @BeforeEach
    void setUp() {
        externalBookService = new ExternalBookService(openLibraryClient, openLibraryConfig);
    }

    @Test
    void searchExternalBooks_WithValidQuery_ReturnsBooks() {
        String query = "gatsby";
        when(openLibraryConfig.getDefaultLimit()).thenReturn(10);
        when(openLibraryConfig.getMaxLimit()).thenReturn(50);

        OpenLibraryDocDTO doc = new OpenLibraryDocDTO();
        doc.setTitle("The Great Gatsby");
        doc.setAuthorName(Arrays.asList("F. Scott Fitzgerald"));
        doc.setFirstPublishYear(1925);

        OpenLibrarySearchResponseDTO response = new OpenLibrarySearchResponseDTO();
        response.setNumFound(1);
        response.setDocs(Collections.singletonList(doc));

        when(openLibraryClient.searchBooks(eq(query), eq(10))).thenReturn(response);

        List<ExternalBookResponseDTO> result = externalBookService.searchExternalBooks(query, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("The Great Gatsby", result.get(0).getTitle());
        assertEquals("F. Scott Fitzgerald", result.get(0).getAuthor());
        assertEquals(1925, result.get(0).getPublishYear());
    }

    @Test
    void searchExternalBooks_WithEmptyQuery_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            externalBookService.searchExternalBooks("", null));
    }

    @Test
    void searchExternalBooks_WithNullQuery_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            externalBookService.searchExternalBooks(null, null));
    }

    @Test
    void searchExternalBooks_WithBlankQuery_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            externalBookService.searchExternalBooks("   ", null));
    }

    @Test
    void searchExternalBooks_WithLimitExceedingMax_UsesMaxLimit() {
        String query = "test";
        when(openLibraryConfig.getMaxLimit()).thenReturn(50);

        when(openLibraryClient.searchBooks(eq(query), eq(50))).thenReturn(null);

        externalBookService.searchExternalBooks(query, 100);

        verify(openLibraryClient).searchBooks(query, 50);
    }

    @Test
    void searchExternalBooks_WhenApiReturnsNull_ReturnsEmptyList() {
        String query = "test";
        when(openLibraryConfig.getDefaultLimit()).thenReturn(10);
        when(openLibraryClient.searchBooks(eq(query), anyInt())).thenReturn(null);

        List<ExternalBookResponseDTO> result = externalBookService.searchExternalBooks(query, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void searchExternalBooks_WhenApiReturnsEmptyDocs_ReturnsEmptyList() {
        String query = "nonexistent";
        when(openLibraryConfig.getDefaultLimit()).thenReturn(10);

        OpenLibrarySearchResponseDTO response = new OpenLibrarySearchResponseDTO();
        response.setNumFound(0);
        response.setDocs(Collections.emptyList());

        when(openLibraryClient.searchBooks(eq(query), eq(10))).thenReturn(response);

        List<ExternalBookResponseDTO> result = externalBookService.searchExternalBooks(query, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void searchExternalBooks_WithCustomLimit_UsesProvidedLimit() {
        String query = "test";
        int customLimit = 25;
        when(openLibraryConfig.getMaxLimit()).thenReturn(50);

        when(openLibraryClient.searchBooks(eq(query), eq(customLimit))).thenReturn(null);

        externalBookService.searchExternalBooks(query, customLimit);

        verify(openLibraryClient).searchBooks(query, customLimit);
    }
}
