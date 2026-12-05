package com.bush.skygate.common.crypto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;


public class BlindIndexPropertiesTest {
    private static final String FAKE_KEY = "2BXdZ8F3ncTx7Rt34MgzZaUjy1ugrc/NmuIl9FKOyBI=";
    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void key_validBase64Of32Bytes_hasNoViolations(){
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);

        var violations = VALIDATOR.validate(properties);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "     ",
            "not-;base64!!!",
            "AAAA=", // 4 chars (to short)
            "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=", //44 chars + = (to long)
            "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA" // correct 43 chars without =
    })
    void key_invalidKeyPatter_isRejected(String key){
        BlindIndexProperties properties = new BlindIndexProperties(key);
        var violations = VALIDATOR.validate(properties);

        assertThat(violations)
                .isNotEmpty()
                .extracting(v -> v.getPropertyPath().toString())
                .containsOnly("key");
    }

    @Test
    void toString_doesNotExposeKey(){
        BlindIndexProperties properties = new BlindIndexProperties(FAKE_KEY);
        String result = properties.toString();
        assertThat(result)
                .isNotBlank()
                .contains("****")
                .doesNotContain(FAKE_KEY);
    }
}


