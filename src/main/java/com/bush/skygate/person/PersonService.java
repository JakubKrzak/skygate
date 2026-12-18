package com.bush.skygate.person;

import com.bush.skygate.common.crypto.BlindIndexService;
import com.bush.skygate.common.crypto.CryptoService;
import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import com.bush.skygate.person.exception.PersonAlreadyExistsException;
import com.bush.skygate.person.exception.PersonNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

/**
 * Business logic for persons: registering them and returning their verification data.
 * <p>
 * Read-only by default; methods that save data override this with {@code @Transactional}.
 */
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


    /**
     * Registers a person. The document number is stored only as a hash (for
     * duplicate lookup) and as ciphertext, never in plain text.
     *
     * @return the saved person, with the document number as sent in the request
     * @throws PersonAlreadyExistsException if the database rejects the insert as a duplicate
     */
    @Transactional
    @Valid
    public PersonVerificationResponse createPerson(PersonCreateRequest request){
        String documentNumber = request.documentNumber().value();
        String documentNumberHash = blindIndexService.hash(documentNumber);
        String documentNumberEncrypted = cryptoService.encrypt(documentNumber);
        String keyVersion = cryptoService.getCurrentEncryptionKeyVersion();

        Person personEntity = mapper.toEntity(request, documentNumberHash, documentNumberEncrypted, keyVersion);

        try {
            Person newPerson = personRepository.saveAndFlush(personEntity);
            return mapper.toResponse(newPerson, documentNumber);
        } catch (DataIntegrityViolationException e) {
            throw new PersonAlreadyExistsException();
        }
    }

    /**
     * Finds a person by public id and decrypts the document number using the
     * key version saved on that row.
     *
     * @throws PersonNotFoundException if no person has this public id
     */
    public PersonVerificationResponse getByPublicId(UUID publicId){
         Person person = personRepository.findByPublicId(publicId)
                 .orElseThrow(() -> new PersonNotFoundException(publicId));

         String documentNumber = cryptoService.decrypt(person.getDocumentNumberEncrypted(), person.getKeyVersion());

         return mapper.toResponse(person, documentNumber);
         }

    /**
     * Returns the person entity for use by other services.
     *
     * @throws PersonNotFoundException if no person has this public id
     */
    public Person getPersonOrThrow(UUID publicId){
        return personRepository.findByPublicId(publicId)
                .orElseThrow(() -> new PersonNotFoundException(publicId));
    }



    }


