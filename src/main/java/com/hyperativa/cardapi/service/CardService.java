package com.hyperativa.cardapi.service;

import com.hyperativa.cardapi.dto.BatchUploadResponse;
import com.hyperativa.cardapi.dto.CardRequest;
import com.hyperativa.cardapi.dto.CardResponse;
import com.hyperativa.cardapi.entity.Card;
import com.hyperativa.cardapi.entity.User;
import com.hyperativa.cardapi.exception.CardAlreadyExistsException;
import com.hyperativa.cardapi.exception.CardNotFoundException;
import com.hyperativa.cardapi.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final EncryptionService encryptionService;

    @Transactional
    public CardResponse createCard(CardRequest request) {
        String cardNumber = request.getCardNumber();
        String encryptedCardNumber = encryptionService.encrypt(cardNumber);

        if (cardRepository.existsByCardNumber(encryptedCardNumber)) {
            throw new CardAlreadyExistsException("Card number already exists");
        }

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Card card = Card.builder()
                .cardNumber(encryptedCardNumber)
                .createdBy(currentUser)
                .build();

        Card savedCard = cardRepository.save(card);

        return CardResponse.builder()
                .id(savedCard.getId())
                .createdAt(savedCard.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public CardResponse findCardByNumber(String cardNumber) {
        String encryptedCardNumber = encryptionService.encrypt(cardNumber);

        Card card = cardRepository.findByCardNumber(encryptedCardNumber)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));

        return CardResponse.builder()
                .id(card.getId())
                .createdAt(card.getCreatedAt())
                .build();
    }

    @Transactional
    public BatchUploadResponse uploadCardsFromFile(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int duplicateCount = 0;
        int errorCount = 0;
        int totalProcessed = 0;

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                totalProcessed++;

                String cardNumber = line.trim();

                if (cardNumber.isEmpty()) {
                    continue;
                }

                if (!cardNumber.matches("^[0-9]{13,19}$")) {
                    errors.add("Line " + lineNumber + ": Invalid card number format - " + cardNumber);
                    errorCount++;
                    continue;
                }

                try {
                    String encryptedCardNumber = encryptionService.encrypt(cardNumber);

                    if (cardRepository.existsByCardNumber(encryptedCardNumber)) {
                        duplicateCount++;
                        continue;
                    }

                    Card card = Card.builder()
                            .cardNumber(encryptedCardNumber)
                            .createdBy(currentUser)
                            .build();

                    cardRepository.save(card);
                    successCount++;

                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": Error processing card - " + e.getMessage());
                    errorCount++;
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        }

        return BatchUploadResponse.builder()
                .totalProcessed(totalProcessed)
                .successCount(successCount)
                .duplicateCount(duplicateCount)
                .errorCount(errorCount)
                .errors(errors)
                .build();
    }
}

