package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * Maps between {@link Person} and its DTOs. Hashing and encryption happen in the service, not here.
 */
@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PersonMapper {
    /** Builds a new person; the document number arrives already hashed and encrypted. */
    Person toEntity(PersonCreateRequest request,
                    String documentNumberHash,
                    String documentNumberEncrypted,
                    String keyVersion);

    /** Builds the response; {@code documentNumber} is the decrypted value. */
    PersonVerificationResponse toResponse(Person person, String documentNumber);
}
