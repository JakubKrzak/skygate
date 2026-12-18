package com.bush.skygate.common.error;

import com.bush.skygate.person.exception.InvalidDocumentNumberException;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/** Translates exceptions from all controllers into RFC 9457 {@code ProblemDetail} responses. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles expected business errors; the HTTP status comes from {@link ErrorCode}.
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex, HttpServletRequest request){

        log.warn("Business rule violated: code={}, path={}, message={}",
                ex.getCode(), request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getCode().getStatus(), ex.getMessage());
        problem.setTitle(ex.getCode().getStatus().getReasonPhrase());
        problem.setProperty("code", ex.getCode().name());
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    /**
     * Safety net for anything unexpected. The client gets a generic message;
     * the full stack trace goes to the log only.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request){
        log.error("Unexpected error on {}", request.getRequestURI(), ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");

        problem.setTitle("Internal Server Error");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    /** Returns a specific error code when the body contains an invalid document number. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request){
        if(ex.getMostSpecificCause() instanceof InvalidDocumentNumberException cause){
            log.warn("Invalid document number signature in request body");
            ErrorCode code = ErrorCode.INVALID_DOCUMENT_NUMBER;
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.getStatus(), cause.getMessage());
            problem.setTitle(code.getStatus().getReasonPhrase());
            problem.setProperty("code", code.name());

            return handleExceptionInternal(ex, problem, headers, code.getStatus(), request);
        }
        return super.handleHttpMessageNotReadable(ex, headers, status, request);
    }



    /** Returns 400 with a map of invalid fields and their messages. */
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        ErrorCode code = ErrorCode.VALIDATION_FAILED;

        List<FieldError> errors = ex.getBindingResult().getFieldErrors();

        Map<String, String> validExceptionMap = new HashMap<>();
        for(FieldError error: errors){
            validExceptionMap.put(error.getField(), error.getDefaultMessage());
        }
        log.warn("Validation failed: {}", validExceptionMap);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.getStatus(), "Request validation failed");
        problem.setTitle(code.getStatus().getReasonPhrase());
        problem.setProperty("code", code.name());
        problem.setProperty("errors", validExceptionMap);

        return handleExceptionInternal(ex, problem, headers, code.getStatus(), request);
    }

    /** Maps "not found" errors to 404. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex){
        log.debug("Resource not found {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Maps "already exists" errors to 409 Conflict.
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ProblemDetail handelAlreadyExists(ResourceAlreadyExistsException ex){
        log.debug("Resource already exists {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

}
