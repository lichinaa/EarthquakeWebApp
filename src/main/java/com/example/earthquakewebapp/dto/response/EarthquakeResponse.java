package com.example.earthquakewebapp.dto.response;

import java.time.Instant;

import lombok.Builder;

@Builder
public record EarthquakeResponse(
        Long id,
        double magnitude,
        String magType,
        String place,
        String title,
        Instant time,
        double latitude,
        double longitude
) {
}

