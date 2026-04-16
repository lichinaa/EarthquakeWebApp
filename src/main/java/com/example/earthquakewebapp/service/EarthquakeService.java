package com.example.earthquakewebapp.service;

import com.example.earthquakewebapp.dto.response.EarthquakeResponse;
import com.example.earthquakewebapp.dto.response.FetchEarthquakesResponse;

import java.util.List;

public interface EarthquakeService {

    List<EarthquakeResponse> getAllEarthquakes();

    FetchEarthquakesResponse fetchAndStoreEarthquakes();

    void deleteById(Long id);
}
