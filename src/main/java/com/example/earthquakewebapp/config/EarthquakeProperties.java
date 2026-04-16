package com.example.earthquakewebapp.config;

import java.time.Instant;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "earthquake")
public record EarthquakeProperties(
        String feedUrl,
        double minimumMagnitude,
        Instant fetchAfterTimestamp
) {
}
