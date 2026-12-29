package com.bush.skygate.person;

import com.bush.skygate.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Locale;

/**
 * A real person with the travel document used to verify identity at the airport.
 * <p>
 * The document number is never stored in plain text: a blind index hash allows lookups,
 * and the encrypted value allows decryption for authorized operators.
 */
@Entity
@Table(name = "person")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Person extends BaseEntity {

    @Column(name = "first_name", length = 60, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 60, nullable = false)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "gender", length = 1, nullable = false)
    private Gender gender;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "nationality", length = 3, nullable = false)
    private String nationality;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "document_type", length = 1, nullable = false)
    private DocumentType documentType;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "document_issuing_country", length = 3, nullable = false)
    private String documentIssuingCountry;

    @Column(name = "document_expire_date", nullable = false)
    private LocalDate documentExpiryDate;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "document_number_hash", length = 64, nullable = false)
    private String documentNumberHash;

    @Column(name = "document_number_encrypted", length = 255, nullable = false)
    private String documentNumberEncrypted;

    @Column(name = "key_version", length = 3, nullable = false)
    private String keyVersion;

    /**
     * Creates a person. Names are trimmed; country codes are stored in upper case.
     *
     * @param documentNumberHash      blind index hash of the document number, used for lookups
     * @param documentNumberEncrypted encrypted document number
     * @param keyVersion              version of the encryption key used
     */
    public Person(String firstName, String lastName, LocalDate dateOfBirth, Gender gender,
                  String nationality, DocumentType documentType, String documentIssuingCountry,
                  LocalDate documentExpiryDate, String documentNumberHash,
                  String documentNumberEncrypted, String keyVersion) {
        this.firstName = firstName.strip();
        this.lastName = lastName.strip();
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.nationality = nationality.toUpperCase(Locale.ROOT);
        this.documentType = documentType;
        this.documentIssuingCountry = documentIssuingCountry.toUpperCase(Locale.ROOT);
        this.documentExpiryDate = documentExpiryDate;
        this.documentNumberHash = documentNumberHash;
        this.documentNumberEncrypted = documentNumberEncrypted;
        this.keyVersion = keyVersion;
    }
}
