package com.bush.skygate.person.dto;

import java.util.UUID;

/**
 * Short person description nested in other responses. Carries no document data or date of birth.
 *
 * @param publicId  public id of the person
 * @param firstName first name
 * @param lastName  last name
 */
public record PersonSummaryResponse(
        UUID publicId,
        String firstName,
        String lastName
) {
}
