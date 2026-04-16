package com.example.earthquakewebapp.exception;

public class DatabaseOperationException extends RuntimeException {

    public DatabaseOperationException(String operation, Throwable cause) {
        super("Database operation failed while %s".formatted(operation), cause);
    }
}
