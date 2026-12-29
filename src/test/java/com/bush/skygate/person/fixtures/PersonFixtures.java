package com.bush.skygate.person.fixtures;

import com.bush.skygate.person.DocumentNumber;
import com.bush.skygate.person.DocumentType;
import com.bush.skygate.person.Gender;
import com.bush.skygate.person.Person;
import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Test data for person tests. Constants are shared, every factory method
 * returns a new object. All of them describe the same person.
 */
public final class PersonFixtures {

    private PersonFixtures() {}

    public static final UUID PUBLIC_ID = UUID.fromString("24eac701-372f-4ded-9e40-44739cf5a3b2");
    public static final String DOCUMENT_NUMBER = "AB1234567";
    public static final String DOCUMENT_CIPHERTEXT = "ZmFrZS1jaXBoZXJ0ZXh0";
    public static final String DOCUMENT_HASH = "a".repeat(64);
    public static final String KEY_VERSION = "000";
    public static final Instant CREATED_AT = Instant.parse("2026-01-15T10:00:00Z");

    public static final UUID INFANT_PUBLIC_ID = UUID.fromString("9d3f6a1c-5b82-4e07-8c41-7a2e0b9d6f35");
    public static final String INFANT_DOCUMENT_HASH = "b".repeat(64); // differs from DOCUMENT_HASH: the hash is unique per person

    public static final String TEMPLATE_DOCUMENT_HASH = "c".repeat(64);
    public static final String TEMPLATE_DOCUMENT_CIPHERTEXT = "dGVtcGxhdGUtY2lwaGVydGV4dA==";
    public static final String TEMPLATE_KEY_VERSION = "001";

    /** Entity as the mapper returns it, before save: no id or timestamps. */
    public static Person createNewPerson() {
        return new Person(
                "Jan",
                "Kowalski",
                LocalDate.of(1995, 3, 14),
                Gender.M,
                "POL",
                DocumentType.PASSPORT,
                "POL",
                LocalDate.of(2032, 6, 30),
                DOCUMENT_HASH,
                DOCUMENT_CIPHERTEXT,
                KEY_VERSION
        );
    }

    /**
     * Entity before save with custom personal data. Document hash, ciphertext and key version
     * are fixed and differ from {@link #createNewPerson()}. The hash is unique in the database,
     * so only one person created by this method can be saved per test.
     */
    public static Person createNewPersonTemplate(String firstName, String lastName, LocalDate dateOfBirth,
                                                 Gender gender, String nationality, DocumentType documentType,
                                                 String documentIssuingCountry, LocalDate documentExpiryDate) {
        return new Person(
                firstName,
                lastName,
                dateOfBirth,
                gender,
                nationality,
                documentType,
                documentIssuingCountry,
                documentExpiryDate,
                TEMPLATE_DOCUMENT_HASH,
                TEMPLATE_DOCUMENT_CIPHERTEXT,
                TEMPLATE_KEY_VERSION
        );
    }

    /** Entity as loaded from the database: id, public id and timestamps set via reflection. */
    public static Person createSavedPerson() {
        Person person = createNewPerson();
        ReflectionTestUtils.setField(person, "id", 1L);
        ReflectionTestUtils.setField(person, "publicId", PUBLIC_ID);
        ReflectionTestUtils.setField(person, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(person, "updatedAt", CREATED_AT);
        return person;
    }

    /** Infant entity before save; born 2026-03-01, so 0 years old on the 2026-12-10 departure. */
    public static Person createNewInfantPerson() {
        return new Person(
                "Adam",
                "Kowalski",
                LocalDate.of(2026, 3, 1),
                Gender.M,
                "POL",
                DocumentType.PASSPORT,
                "POL",
                LocalDate.of(2031, 6, 30),
                INFANT_DOCUMENT_HASH,
                DOCUMENT_CIPHERTEXT,
                KEY_VERSION
        );
    }

    /** Infant as loaded from the database: id, public id and timestamps set via reflection. */
    public static Person createSavedInfantPerson() {
        Person person = createNewInfantPerson();
        ReflectionTestUtils.setField(person, "id", 2L);
        ReflectionTestUtils.setField(person, "publicId", INFANT_PUBLIC_ID);
        ReflectionTestUtils.setField(person, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(person, "updatedAt", CREATED_AT);
        return person;
    }

    /** Response expected for {@link #createSavedPerson()} with the decrypted document number. */
    public static PersonVerificationResponse createVerificationResponse() {
        return new PersonVerificationResponse(
                PUBLIC_ID,
                "Jan",
                "Kowalski",
                LocalDate.of(1995, 3, 14),
                Gender.M,
                "POL",
                DocumentType.PASSPORT,
                "POL",
                LocalDate.of(2032, 6, 30),
                DOCUMENT_NUMBER          // decrypted, plain text
        );
    }

    /** Valid registration request for the same person. */
    public static PersonCreateRequest createPersonCreateRequest() {
        return new PersonCreateRequest(
                "Jan",
                "Kowalski",
                LocalDate.of(1995, 3, 14),
                "POL",
                Gender.M,
                DocumentType.PASSPORT,
                "POL",
                LocalDate.of(2032, 6, 30),
                new DocumentNumber(DOCUMENT_NUMBER)
        );
    }

}
