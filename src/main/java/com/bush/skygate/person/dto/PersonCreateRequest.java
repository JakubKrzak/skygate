package com.bush.skygate.person.dto;

import com.bush.skygate.person.DocumentNumber;
import com.bush.skygate.person.DocumentType;
import com.bush.skygate.person.Gender;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Request to register a person with a travel document.
 *
 * @param nationality           3-letter country code
 * @param documentIssuingCountry 3-letter country code of the issuing state
 * @param documentNumber        document number in plain text; it is hashed and encrypted before saving
 */
public record PersonCreateRequest(

        @NotBlank(message = "First name must not be blank")
        @Size(max = 60, message = "First name must be at most {max} characters")
        String firstName,

        @NotBlank(message = "Last name must not be blank")
        @Size(max = 60, message = "Last name must be at most {max} characters")
        String lastName,

        @NotNull(message = "Date of birth is required")
        @PastOrPresent(message = "Date of birth must not be in the future")
        LocalDate dateOfBirth,

        @NotBlank(message = "Nationality is required")
        @Pattern(regexp = "[A-Za-z]{3}", message = "Nationality must be a 3-letter country code")
        String nationality,

        @NotNull(message = "Gender is required")
        Gender gender,

        @NotNull(message = "Document type is required")
        DocumentType documentType,

        @NotBlank(message = "Document issuing country is required")
        @Pattern(regexp = "[A-Za-z]{3}", message = "Document issuing country must be a 3-letter country code")
        String documentIssuingCountry,

        @NotNull(message = "Document expiry date is required")
        @FutureOrPresent(message = "Document must not be expired")
        LocalDate documentExpiryDate,

        @NotNull(message = "Document number is required")
        DocumentNumber documentNumber
        ) {}
