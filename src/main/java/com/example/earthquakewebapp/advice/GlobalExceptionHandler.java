package com.example.earthquakewebapp.advice;

import java.time.OffsetDateTime;

import com.example.earthquakewebapp.exception.DatabaseOperationException;
import com.example.earthquakewebapp.exception.ExternalApiException;
import com.example.earthquakewebapp.exception.InvalidEarthquakeFeedException;
import com.example.earthquakewebapp.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ExceptionResponse> handleExternalApiException(ExternalApiException exception, WebRequest request) {
        log.error("External API call failed", exception);
        return buildError(HttpStatus.BAD_GATEWAY, "EXTERNAL_API_FAILURE", exception.getMessage(), request);
    }

    @ExceptionHandler(InvalidEarthquakeFeedException.class)
    public ResponseEntity<ExceptionResponse> handleInvalidFeedException(InvalidEarthquakeFeedException exception, WebRequest request) {
        log.error("Invalid earthquake feed received", exception);
        return buildError(HttpStatus.BAD_GATEWAY, "INVALID_EARTHQUAKE_FEED", exception.getMessage(), request);
    }

    @ExceptionHandler({DatabaseOperationException.class, DataAccessException.class})
    public ResponseEntity<ExceptionResponse> handleDatabaseException(Exception exception, WebRequest request) {
        log.error("Database operation failed", exception);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "DATABASE_ERROR", exception.getMessage(), request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleResourceNotFound(ResourceNotFoundException exception, WebRequest request) {
        return buildError(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", exception.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleGenericException(Exception exception, WebRequest request) {
        log.error("Unexpected error", exception);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "An unexpected error occurred", request);
    }

    private ResponseEntity<ExceptionResponse> buildError(HttpStatus status, String code, String message, WebRequest request) {
        ExceptionResponse body = new ExceptionResponse(
                status.getReasonPhrase(),
                code,
                withPath(message, request),
                OffsetDateTime.now()
        );
        return ResponseEntity.status(status).body(body);
    }

    private String withPath(String message, WebRequest request) {
        if (request instanceof ServletWebRequest servletWebRequest) {
            return "%s (path: %s)".formatted(message, servletWebRequest.getRequest().getRequestURI());
        }
        return message;
    }
}

