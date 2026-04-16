package com.example.earthquakewebapp.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

import com.example.earthquakewebapp.dto.response.EarthquakeResponse;
import com.example.earthquakewebapp.dto.response.FetchEarthquakesResponse;
import com.example.earthquakewebapp.entity.Earthquake;
import com.example.earthquakewebapp.exception.ExternalApiException;
import com.example.earthquakewebapp.exception.InvalidEarthquakeFeedException;
import com.example.earthquakewebapp.repository.EarthquakeRepository;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@ActiveProfiles("test")
class EarthquakeServiceIntegrationTest {

    private static MockWebServer mockWebServer;

    @Autowired
    private EarthquakeService earthquakeService;

    @Autowired
    private EarthquakeRepository earthquakeRepository;

    @BeforeAll
    static void beforeAll() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void afterAll() throws IOException {
        mockWebServer.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("earthquake.feed-url", () -> mockWebServer.url("/summary/all_hour.geojson").toString());
        registry.add("earthquake.fetch-after-timestamp", () -> "2024-01-01T00:00:00Z");
        registry.add("earthquake.minimum-magnitude", () -> "2.0");
    }

    @Test
    void fetchAndStoreEarthquakesShouldReplaceExistingRecordsAndApplyFilters() {
        earthquakeRepository.deleteAll();
        earthquakeRepository.save(Earthquake.builder()
                .magnitude(5.0)
                .magType("mb")
                .place("Old record")
                .title("M 5.0 - Old record")
                .eventTime(Instant.parse("2025-01-01T00:00:00Z"))
                .latitude(1.0)
                .longitude(2.0)
                .build());

        mockWebServer.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          \"type\": \"FeatureCollection\",
                          \"features\": [
                            {
                              \"properties\": {
                                \"mag\": 3.5,
                                \"magType\": \"ml\",
                                \"place\": \"10 km S of Test City\",
                                \"title\": \"M 3.5 - 10 km S of Test City\",
                                \"time\": 1710000000000
                              },
                              \"geometry\": {
                                \"coordinates\": [-118.25, 34.05, 10.0]
                              }
                            },
                            {
                              \"properties\": {
                                \"mag\": 1.9,
                                \"magType\": \"ml\",
                                \"place\": \"Filtered by magnitude\",
                                \"title\": \"M 1.9 - Filtered by magnitude\",
                                \"time\": 1710000000000
                              },
                              \"geometry\": {
                                \"coordinates\": [-118.0, 34.0, 8.0]
                              }
                            },
                            {
                              \"properties\": {
                                \"mag\": 4.1,
                                \"magType\": \"mb\",
                                \"place\": \"Filtered by time\",
                                \"title\": \"M 4.1 - Filtered by time\",
                                \"time\": 1600000000000
                              },
                              \"geometry\": {
                                \"coordinates\": [-117.0, 33.5, 12.0]
                              }
                            }
                          ]
                        }
                        """));

        FetchEarthquakesResponse response = earthquakeService.fetchAndStoreEarthquakes();
        List<EarthquakeResponse> storedEarthquakes = earthquakeService.getAllEarthquakes();

        assertThat(response.storedCount()).isEqualTo(1);
        assertThat(response.fetchedCount()).isEqualTo(3);
        assertThat(storedEarthquakes).hasSize(1);
        assertThat(storedEarthquakes.getFirst().title()).isEqualTo("M 3.5 - 10 km S of Test City");
        assertThat(storedEarthquakes.getFirst().time()).isAfter(Instant.parse("2024-01-01T00:00:00Z"));
        assertThat(earthquakeRepository.count()).isEqualTo(1);
    }

    @Test
    void fetchAndStoreEarthquakesShouldThrowInvalidFeedExceptionWhenFeaturesIsMissing() {
        earthquakeRepository.deleteAll();
        mockWebServer.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          \"type\": \"FeatureCollection\",
                          \"metadata\": {
                            \"generated\": 1710000000000
                          }
                        }
                        """));

        assertThatThrownBy(() -> earthquakeService.fetchAndStoreEarthquakes())
                .isInstanceOf(InvalidEarthquakeFeedException.class)
                .hasMessageContaining("valid features array");
    }

    @Test
    void fetchAndStoreEarthquakesShouldThrowExternalApiExceptionWhenUsgsReturnsServerError() {
        earthquakeRepository.deleteAll();
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          \"error\": \"temporary upstream issue\"
                        }
                        """));

        assertThatThrownBy(() -> earthquakeService.fetchAndStoreEarthquakes())
                .isInstanceOf(ExternalApiException.class)
                .hasMessageContaining("returned status 500");
    }
}
