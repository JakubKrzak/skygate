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

@Component
public class BlindIndexService {
    private static final int KEY_LENGTH_BYTES = 32;
    private static final int HASH_LENGTH_BYTES = 32;
    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKey secretKey;



    public BlindIndexService(BlindIndexProperties blindIndexProperties){
        this.secretKey = createSecretKey(blindIndexProperties.key());
    }

    //Data transformation
    //1.Decode secrete key -> byte[32] <>
    //2.secret key bytes -> SecretKey <>
    //3.Mac + key -> obiekt Mac


//    //hash
//    public String hash(String value){
//        //
//    }

    //klucz zamienic na bajty
    //

    private String requireNonBlank(String key){
        if(key == null){
            throw new IllegalArgumentException("hash key is null");
        }
        if(key.isBlank()){
            throw new IllegalArgumentException("hash key is blank");
        }
        return key;
    }

    private byte[] decodeKey(String key){
        byte[] keyBytes;
        try {
             keyBytes = Base64.getDecoder().decode(key);
        } catch (IllegalArgumentException e){
            throw new IllegalArgumentException("Key is not valid Base64");
        }
        if(keyBytes.length != KEY_LENGTH_BYTES){
            throw new IllegalArgumentException("Key must be %d bytes, current length of bytes=%d"
                    .formatted(KEY_LENGTH_BYTES, keyBytes.length));
        }
        return keyBytes;
    }

    private SecretKey createSecretKey(String key){
        byte[] keyBytes = decodeKey(requireNonBlank(key));
        return new SecretKeySpec(keyBytes,ALGORITHM);
    }

    private byte[] encodePlainText(String plainText){
        if(plainText == null){
            throw new IllegalArgumentException("plain text is null");
        }
        if(plainText.isBlank()){
            throw new IllegalArgumentException("plain text is empty");
        }
        return plainText.getBytes(StandardCharsets.UTF_8);
    }


    public String hash(String plainText){
        byte[] hashed;
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKey);
            hashed = mac.doFinal(encodePlainText(plainText));
        } catch(GeneralSecurityException e){
            throw new IllegalStateException("Failed to hash ", e);
        }
        if(hashed == null) {
            throw new IllegalStateException("Hash is empty");
        }
        if(hashed.length != HASH_LENGTH_BYTES){
            throw new IllegalArgumentException("Hash bytes length");
        }
        return Base64.getEncoder().encodeToString(hashed);
    }
}
