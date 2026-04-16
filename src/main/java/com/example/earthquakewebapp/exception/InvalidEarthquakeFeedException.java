package com.example.earthquakewebapp.exception;

public class InvalidEarthquakeFeedException extends RuntimeException {

    public InvalidEarthquakeFeedException(Throwable cause) {
        super("Failed to parse USGS GeoJSON response", cause);
    }

    public InvalidEarthquakeFeedException() {
        super("USGS response does not contain a valid features array");
    }
}
