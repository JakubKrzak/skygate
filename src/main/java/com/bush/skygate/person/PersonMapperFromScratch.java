package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;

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
