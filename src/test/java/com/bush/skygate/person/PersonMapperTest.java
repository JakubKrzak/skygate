package com.bush.skygate.person;
import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.bush.skygate.person.fixtures.PersonFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


public class PersonMapperTest {

    private final PersonMapper mapper = new PersonMapperImpl();

    @Test
    void personMapper_returnPersonVerificationResponse_fromPersonEntity(){
        Person entity = createSavedPerson();

        PersonVerificationResponse result = mapper.toResponse(entity, DOCUMENT_NUMBER);

        assertThat(result).isEqualTo(createVerificationResponse());
    }

    @Test
    void personMapper_returnPerson_whenCorrectData(){
        Person result = mapper.toEntity(createPersonCreateRequest(),DOCUMENT_HASH, DOCUMENT_CIPHERTEXT, KEY_VERSION);
        assertThat(result)
                .usingRecursiveComparison()
                .ignoringFields("id", "publicId", "createdAt", "updatedAt")
                .isEqualTo(createSavedPerson());
    }




}
