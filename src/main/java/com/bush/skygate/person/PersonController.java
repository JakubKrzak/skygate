package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST endpoints for persons.
 */
@RestController
@RequestMapping("/api/v1/persons")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService){
        this.personService = personService;
    }

    /**
     * Registers a person.
     *
     * @param request validated person data
     * @return the created person with the decrypted document number
     */
    @PostMapping
    public PersonVerificationResponse createPerson(@Valid @RequestBody PersonCreateRequest request){
        return personService.createPerson(request);
    }

    /**
     * Returns a person by public id, including the decrypted document number.
     *
     * @param publicId externally visible person identifier
     */
    @GetMapping("/{publicId}")
    public PersonVerificationResponse getPersonByPublicId(
            @PathVariable UUID publicId){
        return personService.getByPublicId(publicId);
    }

}
