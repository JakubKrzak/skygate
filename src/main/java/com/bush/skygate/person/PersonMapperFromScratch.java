package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;

/**
 * Hand-written version of {@link PersonMapper}, kept to compare with the MapStruct-generated one.
 * It is not a Spring bean.
 */
public class PersonMapperFromScratch {
    public Person toEntity(PersonCreateRequest request,
                           String documentNumberHash,
                           String documentNumberEncrypted,
                           String keyVersion){
        return new Person(request.firstName(),
                request.lastName(),
                request.dateOfBirth(),
                request.gender(),
                request.nationality(),
                request.documentType(),
                request.documentIssuingCountry(),
                request.documentExpiryDate(),
                documentNumberHash,
                documentNumberEncrypted,
                keyVersion);
    }

}
