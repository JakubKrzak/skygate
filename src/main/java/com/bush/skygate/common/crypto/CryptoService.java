package com.bush.skygate.common.crypto;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Encrypts and decrypts document numbers using AES-256-GCM.
 *
 * <p>Keys are looked up by version in {@link CryptoProperties}, which allows
 * key rotation. GCM provides both confidentiality and integrity: any change
 * to the ciphertext is detected during decryption.
 */
@Component
public class CryptoService {

        private final CryptoProperties cryptoProperties;
        private final SecureRandom secureRandom = new SecureRandom();
        private static final int KEY_BYTES_LENGTH = 32;
        private static final String ALGORITHM = "AES";
        private static final String CIFER_INSTANCE = "AES/GCM/NoPadding";
        private static final int IV_TAG_LENGTH_BITS = 12;
        private static final int TAG_SIZE = 128;


    public CryptoService(CryptoProperties cryptoProperties){
                this.cryptoProperties = cryptoProperties;
    }


        /**
         * Decrypts a value produced by {@link #encrypt(String)}.
         *
         * <p>The caller must supply the version of the key used for encryption, because
         * it is not stored in the ciphertext. If the data was modified, or the wrong key
         * is used, GCM authentication fails and an exception is thrown. No partial
         * result is ever returned.
         *
         * @param documentNumberCipherText Base64 string returned by {@code encrypt}
         * @param keyVersion               version of the key used to encrypt the value
         * @return the original plain text
         * @throws IllegalArgumentException if the input is not valid Base64, the key
         *                                  version is null, or decryption fails
         *                                  (wrong key, tampered or truncated data)
         * @throws IllegalStateException    if no key exists for {@code keyVersion}
         */
        public String decrypt(String documentNumberCipherText, String keyVersion){

            SecretKey secretKey = getSecretKey(keyVersion);
            byte[] combined = Base64.getDecoder().decode(documentNumberCipherText);

            byte[] iv = Arrays.copyOfRange(combined, 0, IV_TAG_LENGTH_BITS);
            byte[] encrypted = Arrays.copyOfRange(combined, IV_TAG_LENGTH_BITS, combined.length);
            byte[] plaintextBytes;

            try {
                Cipher cipher = Cipher.getInstance(CIFER_INSTANCE);
                cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_SIZE, iv));
                plaintextBytes = cipher.doFinal(encrypted);

            }catch (GeneralSecurityException e){
                throw new IllegalArgumentException("Document number decryption failed", e);
            }

            return new String(plaintextBytes, StandardCharsets.UTF_8);

        }

        /** Returns the version of the key currently used for encryption; store it next to the ciphertext. */
        public String getCurrentEncryptionKeyVersion(){
            return currentVersionKey();
        }

        /**
         * Encrypts a document number with the currently active key.
         *
         * <p>Output is Base64 of {@code [IV (12 bytes)][ciphertext + GCM tag (16 bytes)]}.
         * A fresh random IV is generated on every call, so encrypting the same value
         * twice gives different results. The key version is NOT stored in the output.
         *
         * @param documentNumber plain text to encrypt, must not be null
         * @return Base64-encoded IV and ciphertext
         * @throws IllegalArgumentException if {@code documentNumber} is null, the active
         *                                  key version is null, or encryption fails
         * @throws IllegalStateException    if the active key is missing or malformed
         */
        public String encrypt(String documentNumber){
            if(documentNumber == null){
                throw new IllegalArgumentException("document number is null");
            }

            SecretKey secretKey = getSecretKey(currentVersionKey());
            byte[] iv = generateIv();
            byte[] plainText = encodDocumentNumber(documentNumber);

            byte[] encrypted;
            try{
                Cipher cipher = Cipher.getInstance(CIFER_INSTANCE);

                cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_SIZE, iv));
                encrypted = cipher.doFinal(plainText);
            } catch (GeneralSecurityException e) {
                throw new IllegalArgumentException("Document number encryption failed", e);
            }
            byte[] combined = ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv)
                    .put(encrypted)
                    .array();

            return Base64.getEncoder().encodeToString(combined);
        }

        //Fetch secret key by particular version
        //throw Illegal state exception when key doesn't in hashMap
        private String getKeyByVersion(String version){
            String key = cryptoProperties.keys().get(version);
            if(key == null){
                throw new IllegalStateException("Encryption key version=%s not found".formatted(version));
            }
            return key;
        }

        private byte[] encodDocumentNumber(String documentNumber){
            return documentNumber.getBytes(StandardCharsets.UTF_8);
        }

        private byte[] generateIv(){
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);;
            return iv;
        }

        private String currentVersionKey(){
            return cryptoProperties.currentVersion();
        }

        private SecretKey getSecretKey(String version){
            String encodedKey = getEncodedKey(version);
            byte[] keyBytes = decodeKey(encodedKey, version);
            return new SecretKeySpec(keyBytes, ALGORITHM);
        }

        private String getEncodedKey(String version){
            if (version == null) {
                throw new IllegalArgumentException("key version argument is null");
            }
            return getKeyByVersion(version);
        }

        private byte[] decodeKey(String encodedKey, String version) {
            byte[] keyBytes;
            try {
                keyBytes = Base64.getDecoder().decode(encodedKey);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException(
                        "Encryption key for version %s is not valid Base64".formatted(version));
            }
            if(keyBytes.length != KEY_BYTES_LENGTH) {
                throw new IllegalStateException("Encryption key must be %s bytes, current length of key=%s".formatted(KEY_BYTES_LENGTH ,keyBytes.length));
            }
            return keyBytes;
        }






}
