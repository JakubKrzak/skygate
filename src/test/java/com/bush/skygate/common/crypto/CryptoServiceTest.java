package com.bush.skygate.common.crypto;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CryptoServiceTest {
    private static final String VERSION = "000";
    private static final String DOCUMENT_NUMBER = "ABC123456";

    private static final String FAKE_KEY =
            Base64.getEncoder().encodeToString(new byte[32]);

    private CryptoService cryptoService;

    @BeforeEach
    void setUp(){
        CryptoProperties cryptoProperties = new CryptoProperties(VERSION, Map.of(VERSION, FAKE_KEY));
        cryptoService = new CryptoService(cryptoProperties);
    }
    @Test
    void encrypt_DocumentNumber_HappyPath(){
        String result = cryptoService.encrypt(DOCUMENT_NUMBER);

        byte[] decoded = Base64.getDecoder().decode(result);
        assertThat(result).hasSize(52);
        assertThat(decoded).hasSize(37);
    }
    @Test
    void encrypt_ThrowExceptionWhenDocumentNumber_null(){

        assertThatThrownBy(() -> cryptoService.encrypt(null))
                .isInstanceOf(IllegalArgumentException.class);


//        byte[] decoded = Base64.getDecoder().decode(result);
//        assertThat(result).hasSize(52);
//        assertThat(decoded).hasSize(37);
    }

}
