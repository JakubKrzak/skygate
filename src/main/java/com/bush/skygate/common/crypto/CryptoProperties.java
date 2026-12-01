package com.bush.skygate.common.crypto;

import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.TreeSet;

/**
 * Document number encryption keys, bound from
 * {@code app.document-number-encryption}.
 * <p>
 * More than one version can be configured to allow key rotation.
 * Key values are not validated, and neither is the presence of
 * {@code currentVersion} in {@code keys}.
 * <p>
 * {@code toString()} prints key versions only. Don't log {@code keys()}.
 *
 * @param currentVersion current key version, three digits, e.g. {@code "000"}
 * @param keys           keys by version
 */
@Validated
@ConfigurationProperties(prefix = "app.document-number-encryption")
public record CryptoProperties(

        @NotBlank
        @Pattern(regexp = "\\d{3}")
        String currentVersion,

        @NotEmpty
        Map<@Pattern(regexp = "\\d{3}") String, @NotBlank String> keys
        ) {

    @Override
    public String toString(){
        return "CryptoProperties[currentVersion=%s, keyVersions=%s]"
                .formatted(currentVersion, new TreeSet<>(keys.keySet()));
    }


}
