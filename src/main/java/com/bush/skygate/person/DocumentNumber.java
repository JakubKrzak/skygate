package com.bush.skygate.person;

import com.bush.skygate.person.exception.InvalidDocumentNumberException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record DocumentNumber(String value) {
    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");
    private static final Pattern VALID_FORMAT = Pattern.compile("^[A-Z0-9]{1,20}$");

    public DocumentNumber{
        value = normalize(Objects.requireNonNull(value, "value must not be null"));
        value = validate(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    private static DocumentNumber from(String value) {
        return new DocumentNumber(value);
    }

    @JsonValue
    public String value(){
        return value;
    }

    private static String normalize(String value){
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
                .toUpperCase(Locale.ROOT);
        return SEPARATORS.matcher(normalized).replaceAll("");
    }

    private static String validate(String value) {
        if (!VALID_FORMAT.matcher(value).matches()) {
            throw new InvalidDocumentNumberException();
        }
        return value;
    }

    @Override
    public String toString() {
        return "DocumentNumber[value=*****]";
    }

}
