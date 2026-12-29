package com.bush.skygate.flight;
import com.bush.skygate.flight.dto.FlightCreate;
import com.bush.skygate.flight.dto.FlightResponse;
import com.bush.skygate.flight.dto.FlightSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps between {@link Flight} and its DTOs.
 */
@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FlightMapper{
    /** Full details of a single flight. */
    FlightResponse toResponse(Flight flight);
    /** Short form used in lists. */
    FlightSummaryResponse toSummary(Flight flight);
    /** Maps a list of flights to their short form. */
    List<FlightSummaryResponse> toSummaries(List<Flight> flights);
    /** Builds a new flight entity from a create request. */
    Flight toEntity(FlightCreate request);
}
