package com.bush.skygate.common.crypto;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Locale;

/**
 * Computes a blind index: a keyed HMAC-SHA256 hash of a value, used to search encrypted data.
 * <p>
 * The same input always gives the same hash, so equality lookups work without decrypting,
 * but the hash cannot be reversed without the secret key.
 */
@Component
public class BlindIndexService {
    private static final int KEY_LENGTH_BYTES = 32;
    private static final int HASH_LENGTH_BYTES = 32;
    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKey secretKey;


    /**
     * @param blindIndexProperties configuration holding the Base64-encoded 32-byte key
     * @throws IllegalArgumentException if the key is missing, not valid Base64 or has the wrong length
     */
    public BlindIndexService(BlindIndexProperties blindIndexProperties) {
        this.secretKey = createSecretKey(blindIndexProperties.key());
    }


    private String requireNonBlank(String key) {
        if (key == null) {
            throw new IllegalArgumentException("hash key is null");
        }
        if (key.isBlank()) {
            throw new IllegalArgumentException("hash key is blank");
        }
        return key;
    }

    private byte[] decodeKey(String key) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(key);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Key is not valid Base64");
        }
        if (keyBytes.length != KEY_LENGTH_BYTES) {
            throw new IllegalArgumentException("Key must be %d bytes, current length of bytes=%d"
                    .formatted(KEY_LENGTH_BYTES, keyBytes.length));
        }
        return keyBytes;
    }

    private SecretKey createSecretKey(String key) {
        byte[] keyBytes = decodeKey(requireNonBlank(key));
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    private byte[] encodePlainText(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("plain text is null");
        }
        if (plainText.isBlank()) {
            throw new IllegalArgumentException("plain text is empty");
        }
        return plainText.getBytes(StandardCharsets.UTF_8);
    }


    /**
     * Hashes a value with the secret key.
     *
     * @param plainText the value to hash; must not be {@code null} or blank
     * @return the Base64-encoded HMAC-SHA256 hash
     * @throws IllegalArgumentException if the value is {@code null} or blank
     */
    public String hash(String plainText) {
        byte[] hashed;
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKey);
            hashed = mac.doFinal(encodePlainText(plainText));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to hash ", e);
        }

        if (hashed.length != HASH_LENGTH_BYTES) {
            throw new IllegalArgumentException("Hash bytes length");
        }
        return Base64.getEncoder().encodeToString(hashed);
    }
}
