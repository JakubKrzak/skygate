package com.bush.skygate.person;

import com.bush.skygate.person.exception.InvalidDocumentNumberException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentNumberTest {

    @ParameterizedTest(name = "[{0}] -> [{1}]")
    @CsvSource(delimiter = '|', textBlock = """
            ab123          | AB123
            '  ab-12 3  '  | AB123
            ＡＢ１２３         | AB123
            """)
    void constructor_validInput_normalizesValue(String raw, String expected) {
        assertThat(new DocumentNumber(raw).value()).isEqualTo(expected);
    }

    @Test
    void constructor_nonBreakingSpace_isRemoved() {
        // U+00A0: strip() ignores it, NFKC turns it into a regular space
        assertThat(new DocumentNumber("AB 123").value()).isEqualTo("AB123");
    }

    @Test
    void constructor_null_throws() {
        assertThatThrownBy(() -> new DocumentNumber(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value must not be null");
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {
            "",
            "   ",
            "-",
            "AB@123",
            "Łódź",
            "AB–123",   // en dash, not a hyphen
            "AB​123"    // zero-width space
    })
    void constructor_invalidFormat_throws(String raw) {
        assertThatThrownBy(() -> new DocumentNumber(raw))
                .isInstanceOf(InvalidDocumentNumberException.class);
    }

    @Test
    void constructor_maxLength_isAccepted() {
        String twentyChars = "A".repeat(20);
        assertThat(new DocumentNumber(twentyChars).value()).isEqualTo(twentyChars);
    }

    @Test
    void constructor_overMaxLength_throws() {
        String twentyOneChars = "A".repeat(21);
        assertThatThrownBy(() -> new DocumentNumber(twentyOneChars))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equals_differentSpellingOfSameNumber_areEqual() {
        DocumentNumber first = new DocumentNumber("ab-123");
        DocumentNumber second = new DocumentNumber("AB 123");

        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void toString_doesNotExposeValue() {
        String result = new DocumentNumber("AB123").toString();

        assertThat(result)
                .isNotBlank()
                .contains("*****")
                .doesNotContain("AB123");
    }
}
