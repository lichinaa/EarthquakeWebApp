package com.example.earthquakewebapp.service;

import com.example.earthquakewebapp.entity.Earthquake;

import java.util.List;

public record ParsedEarthquakeFeed(
        int totalFeatures,
        List<Earthquake> earthquakes
) {
}

