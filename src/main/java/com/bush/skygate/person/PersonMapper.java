package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PersonMapper {
    Person toEntity(PersonCreateRequest request,
                    String documentNumberHash,
                    String documentNumberEncrypted,
                    String keyVersion);

    PersonVerificationResponse toResponse(Person person, String documentNumber);
}
