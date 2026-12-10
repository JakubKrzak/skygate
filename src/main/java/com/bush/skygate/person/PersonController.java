package com.bush.skygate.person;

import com.bush.skygate.person.dto.PersonCreateRequest;
import com.bush.skygate.person.dto.PersonVerificationResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/persons")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService){
        this.personService = personService;
    }

    @PostMapping
    public PersonVerificationResponse createPerson(@Valid @RequestBody PersonCreateRequest request){
        return personService.createPerson(request);
    }

    @GetMapping("/{publicId}")
    public PersonVerificationResponse getPersonByPublicId(
            @PathVariable UUID publicId){
        return personService.getByPublicId(publicId);
    }

}
