package com.bush.skygate.common.error;

/**
 * Parent of "not found" errors. Handled as 404 Not Found.
 */
public abstract class ResourceNotFoundException extends RuntimeException{

    protected ResourceNotFoundException(String message){
        super(message);
    }


}
