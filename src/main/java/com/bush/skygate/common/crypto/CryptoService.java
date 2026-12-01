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
import java.util.Base64;

@Component
public class CryptoService {

        private final CryptoProperties cryptoProperties;
        private final SecureRandom secureRandom = new SecureRandom();
        private static final int KEY_BYTES_LENGTH = 32;
        private static final String ALGORITHM = "AES";
        private static final String CIFER_INSTANCE = "AES/GCM/NoPadding";


        public CryptoService(CryptoProperties cryptoProperties){
                this.cryptoProperties = cryptoProperties;
        }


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

                cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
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
            String encodedKey = cryptoProperties.keys().get(version);
            if(encodedKey == null){
                throw new IllegalStateException("Encryption key version=%s not found".formatted(version));
            }
            return encodedKey;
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
