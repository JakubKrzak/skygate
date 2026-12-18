package com.bush.skygate.passenger;

import com.bush.skygate.passenger.dto.PassengerCreateRequest;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for passengers. */
@RestController
@RequestMapping("api/v1/passengers")
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService){
        this.passengerService = passengerService;
    }

    /**
     * {@code POST /api/v1/passengers}: registers a person as a passenger on a flight.
     *
     * @param request validated passenger data
     * @return the created passenger
     */
    @PostMapping
    public PassengerCreateResponse createPassenger(
            @Valid @RequestBody PassengerCreateRequest request
    ){
        return passengerService.createPassenger(request);
    }
}
