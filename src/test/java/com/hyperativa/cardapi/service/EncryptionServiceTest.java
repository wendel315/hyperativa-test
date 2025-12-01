package com.hyperativa.cardapi.service;

import org.junit.jupiter.api.Test;

import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {

    @Test
    void encrypt_Decrypt_Success() throws NoSuchAlgorithmException {
        EncryptionService encryptionService = new EncryptionService();

        String originalData = "1234567890123456";

        String encryptedData = encryptionService.encrypt(originalData);
        assertNotNull(encryptedData);
        assertNotEquals(originalData, encryptedData);

        String decryptedData = encryptionService.decrypt(encryptedData);
        assertEquals(originalData, decryptedData);
    }

    @Test
    void encrypt_SameInput_SameOutput() throws NoSuchAlgorithmException {
        EncryptionService encryptionService = new EncryptionService();

        String data = "1234567890123456";

        String encrypted1 = encryptionService.encrypt(data);
        String encrypted2 = encryptionService.encrypt(data);

        assertEquals(encrypted1, encrypted2);
    }
}

