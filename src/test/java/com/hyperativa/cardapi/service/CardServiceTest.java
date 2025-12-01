package com.hyperativa.cardapi.service;

import com.hyperativa.cardapi.dto.CardRequest;
import com.hyperativa.cardapi.dto.CardResponse;
import com.hyperativa.cardapi.entity.Card;
import com.hyperativa.cardapi.entity.Role;
import com.hyperativa.cardapi.entity.User;
import com.hyperativa.cardapi.exception.CardAlreadyExistsException;
import com.hyperativa.cardapi.exception.CardNotFoundException;
import com.hyperativa.cardapi.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private CardService cardService;

    private User testUser;
    private String testCardNumber;
    private String encryptedCardNumber;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .role(Role.USER)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities())
        );

        testCardNumber = "1234567890123456";
        encryptedCardNumber = "encrypted123";
    }

    @Test
    void createCard_Success() {
        CardRequest request = CardRequest.builder()
                .cardNumber(testCardNumber)
                .build();

        when(encryptionService.encrypt(testCardNumber)).thenReturn(encryptedCardNumber);
        when(cardRepository.existsByCardNumber(encryptedCardNumber)).thenReturn(false);

        Card savedCard = Card.builder()
                .id(1L)
                .cardNumber(encryptedCardNumber)
                .createdBy(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardResponse response = cardService.createCard(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertNotNull(response.getCreatedAt());

        verify(encryptionService).encrypt(testCardNumber);
        verify(cardRepository).existsByCardNumber(encryptedCardNumber);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_AlreadyExists_ThrowsException() {
        CardRequest request = CardRequest.builder()
                .cardNumber(testCardNumber)
                .build();

        when(encryptionService.encrypt(testCardNumber)).thenReturn(encryptedCardNumber);
        when(cardRepository.existsByCardNumber(encryptedCardNumber)).thenReturn(true);

        assertThrows(CardAlreadyExistsException.class, () -> cardService.createCard(request));

        verify(encryptionService).encrypt(testCardNumber);
        verify(cardRepository).existsByCardNumber(encryptedCardNumber);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void findCardByNumber_Success() {
        Card card = Card.builder()
                .id(1L)
                .cardNumber(encryptedCardNumber)
                .createdBy(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(encryptionService.encrypt(testCardNumber)).thenReturn(encryptedCardNumber);
        when(cardRepository.findByCardNumber(encryptedCardNumber)).thenReturn(Optional.of(card));

        CardResponse response = cardService.findCardByNumber(testCardNumber);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertNotNull(response.getCreatedAt());

        verify(encryptionService).encrypt(testCardNumber);
        verify(cardRepository).findByCardNumber(encryptedCardNumber);
    }

    @Test
    void findCardByNumber_NotFound_ThrowsException() {
        when(encryptionService.encrypt(testCardNumber)).thenReturn(encryptedCardNumber);
        when(cardRepository.findByCardNumber(encryptedCardNumber)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.findCardByNumber(testCardNumber));

        verify(encryptionService).encrypt(testCardNumber);
        verify(cardRepository).findByCardNumber(encryptedCardNumber);
    }
}

