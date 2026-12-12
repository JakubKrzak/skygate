package com.bush.skygate.common.crypto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Secret key for the document number blind index, bound from
 * {@code app.document-number-hash}.
 * <p>
 * The key is a single, unversioned HMAC-SHA256 key. Rotating it requires
 * recomputing the blind index for every stored document number, so it is
 * not handled by versioning as encryption keys are.
 * <p>
 * The key must be Base64 of exactly 32 bytes. Invalid or missing key stops
 * application startup. Must be different from any encryption key.
 * <p>
 * {@code toString()} masks the key. Don't log {@code key()}.
 *
 * @param key Base64-encoded 32-byte HMAC key
 */
@Validated
@ConfigurationProperties(prefix = "app.document-number-hash")
public record BlindIndexProperties (
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9+/]{43}=")
        String key
){
    @Override
    public String toString(){
        return "BlindIndexProperties[key=****]";
    }
}
