package com.bush.skygate.common.crypto;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Base64;
import java.util.stream.Stream;

public class BlindIndexServiceTest {
    private static final String FAKE_KEY = "2BXdZ8F3ncTx7Rt34MgzZaUjy1ugrc/NmuIl9FKOyBI=";

    private static BlindIndexService validService(){
        return new BlindIndexService(new BlindIndexProperties(FAKE_KEY));
    }



    //encode plain text
    //plain text == null, empty

    //hash
    //hash is empty
    //hashed.lenth != hash_length_bytes
    //hash zwraca stringa

    public static Stream<Named<byte[]>> invalidKeyLength(){
        return Stream.of(
                Named.of("one byte too short", new byte[31]),
                Named.of("one byte too long", new byte[33])
        );
    }


    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidKeyLength")
    void constructor_invalidKeyLength(byte[] keyBytes){
        String encodedKey = Base64.getEncoder().encodeToString(keyBytes);
        BlindIndexProperties properties = new BlindIndexProperties(encodedKey);

        assertThatThrownBy(() -> new BlindIndexService(properties))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullSource
    void constructor_null_throws(String key){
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
    void constructor_empty_throws(String key){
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
    void decodeKey_InvalidKeyFormat_throws(String key){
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
    void hash_isEmptyPlainText_throws(String plainText){
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
        BlindIndexService service = new BlindIndexService(properties);
        assertThatThrownBy(() -> service.hash(plainText))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("plain text is empty");
    }

    @ParameterizedTest
    @NullSource
    void hash_isNullPlainText_throws(String plainText){
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
        BlindIndexService service = new BlindIndexService(properties);
        assertThatThrownBy(() -> service.hash(plainText))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("plain text is null");
    }

//    @Test
//    void hash_isPlaPlainText_throws(String plainText){
//        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
//        BlindIndexService service = new BlindIndexService(properties);
//        assertThatThrownBy(() -> service.hash(plainText))
//                .isInstanceOf(IllegalArgumentException.class)
//                .hasMessage("plain text is null");
//    }



    @Test
    void hash_sameInput_returnsSameHash(){
        String firstInput = "FAKE_DATA";
        String secondInput = "FAKE_DATA";

        BlindIndexService service = validService();
        String firstResult = service.hash(firstInput);
        String secondResult = service.hash(secondInput);
        assertThat(firstResult).isEqualTo(secondResult);
    }

    @Test
    void hash_isNotNull_(){
        String input = "FAKE_DATA";

        BlindIndexService service = validService();
        String result = service.hash(input);

        assertThat(result).isNotNull();
    }

    }



