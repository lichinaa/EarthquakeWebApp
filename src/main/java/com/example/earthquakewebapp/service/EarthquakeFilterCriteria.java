package com.example.earthquakewebapp.service;

import java.time.Instant;

public record EarthquakeFilterCriteria(
        double minimumMagnitude,
        Instant fetchAfterTimestamp
) {
}

