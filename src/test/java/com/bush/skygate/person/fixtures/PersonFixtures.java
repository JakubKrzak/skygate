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

    /** Entity as loaded from the database: id, public id and timestamps set via reflection. */
    public static Person createSavedPerson() {
        Person person = createNewPerson();
        ReflectionTestUtils.setField(person, "id", 1L);
        ReflectionTestUtils.setField(person, "publicId", PUBLIC_ID);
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
