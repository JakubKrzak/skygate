package com.bush.skygate.passenger;

import com.bush.skygate.passenger.dto.PassengerCreateRequest;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.dto.PassengerDetailResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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

    /**
     * {@code GET /api/v1/passengers/{publicId}}: returns the details of one passenger,
     * with short descriptions of the person, flight and booking.
     *
     * @param publicId public id of the passenger
     * @return the passenger details
     */
    @GetMapping("/{publicId}")
    public PassengerDetailResponse getPassenger(
            @PathVariable UUID publicId
    ){
        return passengerService.getPassengerDetailByPublicId(publicId);
    }

}
