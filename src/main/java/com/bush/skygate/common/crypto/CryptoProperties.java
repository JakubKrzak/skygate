package com.bush.skygate.common.crypto;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;
import java.util.TreeSet;

/**
 * Configuration of the keys used for document number encryption,
 * bound from the {@code app.document-number-encryption} prefix.
 * <p>
 * Several key versions can be configured at once to support key rotation.
 * <p>
 * The values are not validated yet. {@code toString()} is overridden
 * so that it never exposes key material, but {@code keys()} still returns it,
 * so its result must not be logged.
 *
 * @param currentVersion identifier of the current key version, e.g. {@code "00"}
 * @param keys           encryption keys mapped by their version identifier
 */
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
