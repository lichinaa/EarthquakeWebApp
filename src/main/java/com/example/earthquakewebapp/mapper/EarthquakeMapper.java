package com.example.earthquakewebapp.mapper;

import com.example.earthquakewebapp.dto.response.EarthquakeResponse;
import com.example.earthquakewebapp.entity.Earthquake;
import org.springframework.stereotype.Component;

@Component
public class EarthquakeMapper {

    public EarthquakeResponse toResponse(Earthquake earthquake) {
        return EarthquakeResponse.builder()
                .id(earthquake.getId())
                .magnitude(earthquake.getMagnitude())
                .magType(earthquake.getMagType())
                .place(earthquake.getPlace())
                .title(earthquake.getTitle())
                .time(earthquake.getEventTime())
                .latitude(earthquake.getLatitude())
                .longitude(earthquake.getLongitude())
                .build();
    }
}
