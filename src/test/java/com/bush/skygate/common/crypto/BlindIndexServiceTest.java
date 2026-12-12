package com.bush.skygate.common.crypto;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import java.util.stream.Stream;

class BlindIndexServiceTest {
    private static final String FAKE_KEY = "2BXdZ8F3ncTx7Rt34MgzZaUjy1ugrc/NmuIl9FKOyBI=";
    private static final String OTHER_FAKE_KEY = "8sSvE+6CiD33xYgcmYdqzC4OGyFzmbyiyk8n9pX+GUI=";
    private static final String PLAIN_TEXT = "FAKE_DATA";
    private static final String OTHER_PLAIN_TEXT = "OTHER_FAKE_DATA";

    private static final String EXPECTED_HASH = "Xv0ImX+B7KftaAFgyNTq1vU+B4VOtL08Uf5fCNhjU9I=";

    private static BlindIndexService validService(String key) {
        return new BlindIndexService(new BlindIndexProperties(key));
    }

    public static Stream<Named<byte[]>> invalidKeyLength() {
        return Stream.of(
                Named.of("one byte too short", new byte[31]),
                Named.of("one byte too long", new byte[33])
        );
    }


    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidKeyLength")
    void constructor_invalidKeyLength(byte[] keyBytes) {
        String encodedKey = Base64.getEncoder().encodeToString(keyBytes);
        BlindIndexProperties properties = new BlindIndexProperties(encodedKey);

        assertThatThrownBy(() -> new BlindIndexService(properties))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullSource
    void constructor_null_throws(String key) {
        BlindIndexProperties properties = new BlindIndexProperties(key);
        assertThatThrownBy(() -> new BlindIndexService(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("hash key is null");
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {
            "     "
    })
    void constructor_empty_throws(String key) {
        BlindIndexProperties properties = new BlindIndexProperties(key);
        assertThatThrownBy(() -> new BlindIndexService(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("hash key is blank");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "AAAA=", // 4 chars + =
            "A-A!"
    })
    void decodeKey_InvalidKeyFormat_throws(String key) {
        BlindIndexProperties properties = new BlindIndexProperties(key);
        assertThatThrownBy(() -> new BlindIndexService(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Key is not valid Base64");
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {
            "     "
    })
    void hash_isEmptyPlainText_throws(String plainText) {
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
        BlindIndexService service = new BlindIndexService(properties);
        assertThatThrownBy(() -> service.hash(plainText))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("plain text is empty");
    }

    @ParameterizedTest
    @NullSource
    void hash_isNullPlainText_throws(String plainText) {
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
        BlindIndexService service = new BlindIndexService(properties);
        assertThatThrownBy(() -> service.hash(plainText))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("plain text is null");
    }

    @Test
    void hash_sameInput_returns_SameHash() {

        BlindIndexService service = validService(FAKE_KEY);
        String firstResult = service.hash(PLAIN_TEXT);
        String secondResult = service.hash(PLAIN_TEXT);
        assertThat(firstResult).isEqualTo(secondResult);
    }

    @Test
    void hash_isNotNull_() {

        BlindIndexService service = validService(FAKE_KEY);
        String result = service.hash(PLAIN_TEXT);

        assertThat(result).isNotNull();
    }

    @Test
    void hash_differentKey_giveDifferentHash() {
        BlindIndexService service1 = validService(FAKE_KEY);
        BlindIndexService service2 = validService(OTHER_FAKE_KEY);

        String resultService1 = service1.hash(PLAIN_TEXT);
        String resultService2 = service2.hash(PLAIN_TEXT);

        assertThat(resultService1).isNotEqualTo(resultService2);
    }


    @Test
    void hash_methodReturnCorrectHash() {
        BlindIndexService service1 = validService(FAKE_KEY);
        String result = service1.hash(PLAIN_TEXT);
        assertThat(result).isEqualTo(EXPECTED_HASH);
    }

    @Test
    void hash_differentInput_ReturnsDifferentHash() {
        BlindIndexService service1 = validService(FAKE_KEY);
        String result1 = service1.hash(PLAIN_TEXT);
        String result2 = service1.hash(OTHER_PLAIN_TEXT);

        assertThat(result1).isNotEqualTo(result2);
    }

    @Test
    void hash_returnCorrectFormat_Base64_44_chars() {
        BlindIndexService service = validService(FAKE_KEY);
        String result = service.hash(PLAIN_TEXT);
        byte[] resultByte = Base64.getDecoder().decode(result);

        assertThat(result.length()).isEqualTo(44);
        assertThat(resultByte.length).isEqualTo(32);
    }

    @Test
    void hash_differentCase_returnsDifferentHash() {
        String lowerCase = "abc";
        String upperCase = "ABC";
        BlindIndexService service = validService(FAKE_KEY);

        String result1 = service.hash(lowerCase);
        String result2 = service.hash(upperCase);

        assertThat(result1).isNotEqualTo(result2);
    }

    @Test
    void hash_leadingWhiteSpaces_returnsDifferentHash() {
        String withoutWhiteSpaces = "ABC";
        String withWhiteSpaces = "           ABC";
        BlindIndexService service = validService(FAKE_KEY);

        String result1 = service.hash(withoutWhiteSpaces);
        String result2 = service.hash(withWhiteSpaces);

        assertThat(result1).isNotEqualTo(result2);
    }
}



