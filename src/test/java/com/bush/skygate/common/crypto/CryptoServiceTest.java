package com.bush.skygate.common.crypto;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.AEADBadTagException;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CryptoServiceTest {
    private static final String VERSION = "000";
    private static final String DOCUMENT_NUMBER = "ABC123456";
    private static final String CIPHER_TEXT = "vE+WU2ab3d5T7C/fdEWyUbqtEgLyZr7am+u4uj9jL0nBPzrUoQ==";

    private static final String FAKE_KEY =
            Base64.getEncoder().encodeToString(new byte[32]);

    private CryptoService cryptoService;

    @BeforeEach
    void setUp(){
        CryptoProperties cryptoProperties = new CryptoProperties(VERSION, Map.of(VERSION, FAKE_KEY));
        cryptoService = new CryptoService(cryptoProperties);
    }
    @Test
    void encryptShouldWorks(){
        String result = cryptoService.encrypt(DOCUMENT_NUMBER);
        byte[] decoded = Base64.getDecoder().decode(result);
        assertThat(result).hasSize(52);
        assertThat(decoded).hasSize(37);
    }
    @Test
    void encrypt_ShouldThrowWhenDocumentNumber_null(){

        assertThatThrownBy(() -> cryptoService.encrypt(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void encryptionTheSameDocumentNumberShouldGiveDifferentCipherText(){
        String result0 = cryptoService.encrypt(DOCUMENT_NUMBER);
        String result1 = cryptoService.encrypt(DOCUMENT_NUMBER);
        assertThat(result0).isNotEqualTo(result1);

    }

    @Test
    void encryptionShouldFailedWhenKeyVersionIsNull() {
        CryptoProperties cryptoProperties = new CryptoProperties(null, Map.of(VERSION, FAKE_KEY));
        cryptoService = new CryptoService(cryptoProperties);
        assertThatThrownBy(() -> cryptoService.encrypt(DOCUMENT_NUMBER))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void successfulEncryptionAndDecryption(){
        String encryptionResult = cryptoService.encrypt(DOCUMENT_NUMBER);
        String result = cryptoService.decrypt(encryptionResult, VERSION);

        assertThat(result).isEqualTo(DOCUMENT_NUMBER);
    }
    @Test
    void decryptionThrowsExceptionWhenOneBitIsDifferent(){
        String result = cryptoService.encrypt(DOCUMENT_NUMBER);

        byte[] cipherBytes = Base64.getDecoder().decode(result);

        cipherBytes[20] ^= 1;
        String cipherBytesString = Base64.getEncoder().encodeToString(cipherBytes);
        assertThatThrownBy(() -> cryptoService.decrypt(cipherBytesString, VERSION))
                .isInstanceOf(IllegalArgumentException.class)
                .hasCauseInstanceOf(AEADBadTagException.class);;
    }


}
