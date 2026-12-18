package com.bush.skygate.common.error;
import com.bush.skygate.common.error.ErrorCode;

/**
 * Base class for violations of a business rule, for example a flight that is not open for booking.
 * <p>
 * Carries an {@link ErrorCode} that decides the HTTP status and the error code in the response.
 */
public class BusinessRuleException extends RuntimeException{
    private final ErrorCode code;

    /**
     * @param code    machine-readable error code, also decides the HTTP status
     * @param message human-readable description for logs and the response
     */
    public BusinessRuleException(ErrorCode code, String message){
        super(message);
        this.code = code;
    }

    public ErrorCode getCode(){
        return code;
    }

}
