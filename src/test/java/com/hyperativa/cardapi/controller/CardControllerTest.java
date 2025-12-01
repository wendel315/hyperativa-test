package com.hyperativa.cardapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyperativa.cardapi.dto.CardRequest;
import com.hyperativa.cardapi.dto.CardResponse;
import com.hyperativa.cardapi.filter.RequestLoggingFilter;
import com.hyperativa.cardapi.security.JwtAuthenticationFilter;
import com.hyperativa.cardapi.service.CardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = CardController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = {RequestLoggingFilter.class, JwtAuthenticationFilter.class}
    )
)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CardService cardService;

    @Test
    @WithMockUser
    void createCard_Success() throws Exception {
        CardRequest request = CardRequest.builder()
                .cardNumber("1234567890123456")
                .build();

        CardResponse response = CardResponse.builder()
                .id(1L)
                .createdAt(LocalDateTime.now())
                .build();

        when(cardService.createCard(any(CardRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/cards")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser
    void findCard_Success() throws Exception {
        CardResponse response = CardResponse.builder()
                .id(1L)
                .createdAt(LocalDateTime.now())
                .build();

        when(cardService.findCardByNumber(anyString())).thenReturn(response);

        mockMvc.perform(get("/api/v1/cards/1234567890123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser
    void createCard_InvalidCardNumber_ReturnsBadRequest() throws Exception {
        CardRequest request = CardRequest.builder()
                .cardNumber("123")
                .build();

        mockMvc.perform(post("/api/v1/cards")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}

