package com.bush.skygate.common.error;

/**
 * Parent of "already exists" errors. Handled as 409 Conflict.
 */
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
