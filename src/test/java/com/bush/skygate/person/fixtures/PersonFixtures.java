package com.bush.skygate.person.fixtures;

import com.bush.skygate.person.DocumentType;
import com.bush.skygate.person.Gender;
import com.bush.skygate.person.Person;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class Fixtures {

    public static final UUID PUBLIC_ID = UUID.fromString("24eac701-372f-4ded-9e40-44739cf5a3b2");
    public static final String DOCUMENT_NUMBER = "AB1234567";
    public static final String DOCUMENT_CIPHERTEXT = "ZmFrZS1jaXBoZXJ0ZXh0";
    public static final String DOCUMENT_HASH = "a".repeat(64);
    public static final String KEY_VERSION = "000";
    public static final Instant CREATED_AT = Instant.parse("2026-01-15T10:00:00Z");

    public static Person createSavedPerson() {
        Person person = new Person(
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
        ReflectionTestUtils.setField(person, "id", 1L);
        ReflectionTestUtils.setField(person, "publicId", PUBLIC_ID);
        ReflectionTestUtils.setField(person, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(person, "updatedAt", CREATED_AT);
        return person;
    }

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
}
