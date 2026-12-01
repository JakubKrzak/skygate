package com.bush.skygate.common.crypto;


import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Map;

class CryptoPropertiesTest {
    private static final String CURRENT_VERSION = "001";
    private static final Map<String, String> KEYS = Map.of(
            "000", "FAKE-KEY-00",
            "001", "FAKE-KEY-01"
    );

    @Test
    void toString_doesNotExposeSecretKeys(){
        CryptoProperties cryptoProperties = new CryptoProperties(CURRENT_VERSION, KEYS);
        String result = cryptoProperties.toString();

        assertThat(result).doesNotContain(KEYS.values());
    }

    @Test
    void toString_includesCurrentVersionAndKeyVersions(){
        CryptoProperties cryptoProperties = new CryptoProperties(CURRENT_VERSION, KEYS);
        String result = cryptoProperties.toString();

        assertThat(result).contains("currentVersion=%s".formatted(CURRENT_VERSION));
        assertThat(result).contains("keyVersions=[000, 001]");
    }
}
