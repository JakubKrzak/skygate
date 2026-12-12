package com.bush.skygate.common.error;

public abstract class ResourceNotFoundException extends RuntimeException{

    protected ResourceNotFoundException(String message){
        super(message);
    }


}
