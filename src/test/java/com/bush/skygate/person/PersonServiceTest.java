package com.bush.skygate.person;

import com.bush.skygate.common.crypto.BlindIndexService;
import com.bush.skygate.common.crypto.CryptoService;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import com.bush.skygate.person.exception.PersonAlreadyExistsException;
import com.bush.skygate.person.exception.PersonNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.bush.skygate.person.fixtures.PersonFixtures.createPersonCreateRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static com.bush.skygate.person.fixtures.PersonFixtures.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    @InjectMocks
    PersonService personService;

    @Mock
    PersonRepository personRepository;
    @Mock
    BlindIndexService blindIndexService;
    @Mock
    PersonMapper mapper;
    @Mock
    CryptoService cryptoService;


    @Test
    void getByPublicId_returnsMapperResult_whenPersonExists(){
        Person entity = createSavedPerson();
        PersonVerificationResponse expectedResult = createVerificationResponse();

        when(personRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.of(entity));
        when(cryptoService.decrypt(DOCUMENT_CIPHERTEXT, KEY_VERSION)).thenReturn(DOCUMENT_NUMBER);
        when(mapper.toResponse(entity, DOCUMENT_NUMBER)).thenReturn(expectedResult);

        PersonVerificationResponse result = personService.getByPublicId(PUBLIC_ID);

        assertThat(result).isSameAs(expectedResult);

    }

    @Test
    void getByPublicId_thrownException_whenPersonDoesNotExists(){

        when(personRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.getByPublicId(PUBLIC_ID))
                .isInstanceOf(PersonNotFoundException.class)
                .hasMessageContaining(PUBLIC_ID.toString());

        verifyNoInteractions(cryptoService, mapper);

    }

    //dodawanie
    // poprawne dodane do abzy
    // nie poprawne i rzucenie

    @Test
    void createPerson_returnCreatedPerson(){
        PersonCreateRequest request = createPersonCreateRequest();
        Person person = createNewPerson();
        PersonVerificationResponse response = createVerificationResponse();

        when(blindIndexService.hash(DOCUMENT_NUMBER)).thenReturn(DOCUMENT_HASH);
        when(cryptoService.encrypt(DOCUMENT_NUMBER)).thenReturn(DOCUMENT_CIPHERTEXT);
        when(cryptoService.getCurrentEncryptionKeyVersion()).thenReturn(KEY_VERSION);
        when(mapper.toEntity(request, DOCUMENT_HASH, DOCUMENT_CIPHERTEXT, KEY_VERSION)).thenReturn(person);
        when(personRepository.saveAndFlush(person)).thenReturn(person);
        when(mapper.toResponse(person, DOCUMENT_NUMBER)).thenReturn(response);

        PersonVerificationResponse result = personService.createPerson(request);

        assertThat(result)
                .usingRecursiveComparison()
                .isEqualTo(response);
    }

    @Test
    void createPerson_throwExceptionWhen_PersonAlreadyExists(){
        PersonCreateRequest request = createPersonCreateRequest();
        Person person = createNewPerson();

        when(blindIndexService.hash(DOCUMENT_NUMBER)).thenReturn(DOCUMENT_HASH);
        when(cryptoService.encrypt(DOCUMENT_NUMBER)).thenReturn(DOCUMENT_CIPHERTEXT);
        when(cryptoService.getCurrentEncryptionKeyVersion()).thenReturn(KEY_VERSION);
        when(mapper.toEntity(request, DOCUMENT_HASH, DOCUMENT_CIPHERTEXT, KEY_VERSION)).thenReturn(person);
        when(personRepository.saveAndFlush(person)).thenThrow(new DataIntegrityViolationException("irrelevant"));

        assertThatThrownBy(() -> personService.createPerson(request))
                .isInstanceOf(PersonAlreadyExistsException.class);
    }


}
