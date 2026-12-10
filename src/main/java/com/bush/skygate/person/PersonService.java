package com.bush.skygate.person;

import com.bush.skygate.common.crypto.BlindIndexService;
import com.bush.skygate.common.crypto.CryptoService;
import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import com.bush.skygate.person.exception.PersonNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PersonService {
    private final PersonMapper mapper;
    private final PersonRepository personRepository;
    private final BlindIndexService blindIndexService;
    private final CryptoService cryptoService;

    PersonService(PersonRepository personRepository, BlindIndexService blindIndexService, CryptoService cryptoService,
                  PersonMapper mapper){
        this.personRepository = personRepository;
        this.blindIndexService = blindIndexService;
        this.cryptoService = cryptoService;
        this.mapper = mapper;
    }


    @Transactional
    @Valid
    public PersonVerificationResponse createPerson(PersonCreateRequest request){
        String documentNumber = request.documentNumber().value();
        String documentNumberHash = blindIndexService.hash(documentNumber);
        String documentNumberEncrypted = cryptoService.encrypt(documentNumber);
        String keyVersion = cryptoService.getCurrentEncryptionKeyVersion();

        Person personEntity = mapper.toEntity(request, documentNumberHash, documentNumberEncrypted, keyVersion);

        try {
            return mapper.toResponse(personRepository.saveAndFlush(personEntity), documentNumber);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException(ErrorCode.PERSON_ALREADY_EXISTS, "Person already exists");
        }
    }

    public PersonVerificationResponse getByPublicId(UUID publicId){
         Person person = personRepository.findByPublicId(publicId)
                 .orElseThrow(() -> new PersonNotFoundException(publicId));

         String documentNumber = cryptoService.decrypt(person.getDocumentNumberEncrypted(), person.getKeyVersion());
         return mapper.toResponse(person, documentNumber);
         }
    }


