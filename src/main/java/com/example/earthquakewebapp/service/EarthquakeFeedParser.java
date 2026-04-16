package com.example.earthquakewebapp.service;

import com.example.earthquakewebapp.entity.Earthquake;
import com.example.earthquakewebapp.exception.InvalidEarthquakeFeedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class EarthquakeFeedParser {

    private final ObjectMapper objectMapper;

    public EarthquakeFeedParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ParsedEarthquakeFeed parse(String rawFeed, EarthquakeFilterCriteria criteria) {
        JsonNode features = extractFeatures(rawFeed);
        List<Earthquake> earthquakes = parseAndFilterEarthquakes(features, criteria);
        return new ParsedEarthquakeFeed(features.size(), earthquakes);
    }

    private JsonNode extractFeatures(String rawFeed) {
        try {
            JsonNode root = objectMapper.readTree(rawFeed);
            JsonNode features = root.path("features");
            if (!features.isArray()) {
                throw new InvalidEarthquakeFeedException();
            }
            return features;
        } catch (JsonProcessingException exception) {
            throw new InvalidEarthquakeFeedException(exception);
        }
    }

    private List<Earthquake> parseAndFilterEarthquakes(JsonNode features, EarthquakeFilterCriteria criteria) {
        List<Earthquake> earthquakes = new ArrayList<>();
        for (JsonNode feature : features) {
            mapFeature(feature, criteria).ifPresent(earthquakes::add);
        }
        log.info("Filtered {} earthquakes based on configured thresholds", earthquakes.size());
        return earthquakes;
    }

    private Optional<Earthquake> mapFeature(JsonNode feature, EarthquakeFilterCriteria criteria) {
        JsonNode propertiesNode = feature.path("properties");
        JsonNode coordinatesNode = feature.path("geometry").path("coordinates");

        if (!coordinatesNode.isArray() || coordinatesNode.size() < 2) {
            return Optional.empty();
        }

        JsonNode magnitudeNode = propertiesNode.get("mag");
        JsonNode timeNode = propertiesNode.get("time");
        JsonNode placeNode = propertiesNode.get("place");
        JsonNode titleNode = propertiesNode.get("title");

        if (magnitudeNode == null || magnitudeNode.isNull()
                || timeNode == null || timeNode.isNull()
                || placeNode == null || placeNode.isNull()
                || titleNode == null || titleNode.isNull()) {
            return Optional.empty();
        }

        double magnitude = magnitudeNode.asDouble();
        Instant eventTime = Instant.ofEpochMilli(timeNode.asLong());
        if (!matchesFilters(magnitude, eventTime, criteria)) {
            return Optional.empty();
        }

        return Optional.of(Earthquake.builder()
                .magnitude(magnitude)
                .magType(propertiesNode.path("magType").asText(null))
                .place(placeNode.asText())
                .title(titleNode.asText())
                .eventTime(eventTime)
                .longitude(coordinatesNode.get(0).asDouble())
                .latitude(coordinatesNode.get(1).asDouble())
                .build());
    }

    private boolean matchesFilters(double magnitude, Instant eventTime, EarthquakeFilterCriteria criteria) {
        return magnitude > criteria.minimumMagnitude()
                && eventTime.isAfter(criteria.fetchAfterTimestamp());
    }
}

