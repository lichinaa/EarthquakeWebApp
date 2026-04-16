package com.example.earthquakewebapp.exception;

public class ExternalApiException extends RuntimeException {

    public ExternalApiException(int statusCode, Throwable cause) {
        super("USGS API returned status %d".formatted(statusCode), cause);
    }

    public ExternalApiException(Throwable cause) {
        super("Failed to fetch earthquake feed from USGS", cause);
    }

    public ExternalApiException() {
        super("USGS API response body was empty");
    }
}
