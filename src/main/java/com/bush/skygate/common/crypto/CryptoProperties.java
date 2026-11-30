package com.bush.skygate.common.crypto;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;
import java.util.TreeSet;

@ConfigurationProperties(prefix = "app.document-number-encryption")
public record CryptoProperties(
        String currentVersion,
        Map<String, String> keys
        ) {

    @Override
    public String toString(){
        return "CryptoProperties[currentVersion=%s, keyVersions=%s]"
                .formatted(currentVersion, new TreeSet<>(keys.keySet()));
    }

}
