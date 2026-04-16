package com.example.earthquakewebapp.dto.response;

import java.util.List;

import lombok.Builder;

@Builder
public record FetchEarthquakesResponse(
        int fetchedCount,
        int storedCount,
        List<EarthquakeResponse> earthquakes
) {
}

