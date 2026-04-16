package com.example.earthquakewebapp.service;

import com.example.earthquakewebapp.client.UsgsEarthquakeClient;
import com.example.earthquakewebapp.config.EarthquakeProperties;
import com.example.earthquakewebapp.dto.response.EarthquakeResponse;
import com.example.earthquakewebapp.dto.response.FetchEarthquakesResponse;
import com.example.earthquakewebapp.entity.Earthquake;
import com.example.earthquakewebapp.exception.DatabaseOperationException;
import com.example.earthquakewebapp.exception.ResourceNotFoundException;
import com.example.earthquakewebapp.mapper.EarthquakeMapper;
import com.example.earthquakewebapp.repository.EarthquakeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class EarthquakeServiceImpl implements EarthquakeService {

    private final UsgsEarthquakeClient usgsEarthquakeClient;
    private final EarthquakeRepository earthquakeRepository;
    private final EarthquakeMapper earthquakeMapper;
    private final EarthquakeFeedParser earthquakeFeedParser;
    private final EarthquakeProperties earthquakeProperties;

    public EarthquakeServiceImpl(
            UsgsEarthquakeClient usgsEarthquakeClient,
            EarthquakeRepository earthquakeRepository,
            EarthquakeMapper earthquakeMapper,
            EarthquakeFeedParser earthquakeFeedParser,
            EarthquakeProperties earthquakeProperties
    ) {
        this.usgsEarthquakeClient = usgsEarthquakeClient;
        this.earthquakeRepository = earthquakeRepository;
        this.earthquakeMapper = earthquakeMapper;
        this.earthquakeFeedParser = earthquakeFeedParser;
        this.earthquakeProperties = earthquakeProperties;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EarthquakeResponse> getAllEarthquakes() {
        try {
            return earthquakeRepository.findAll().stream()
                    .map(earthquakeMapper::toResponse)
                    .toList();
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("loading earthquake data", exception);
        }
    }

    @Override
    @Transactional
    public FetchEarthquakesResponse fetchAndStoreEarthquakes() {
        String rawFeed = usgsEarthquakeClient.fetchEarthquakesFeed();
        EarthquakeFilterCriteria criteria = new EarthquakeFilterCriteria(
                earthquakeProperties.minimumMagnitude(),
                earthquakeProperties.fetchAfterTimestamp()
        );
        ParsedEarthquakeFeed parsedFeed = earthquakeFeedParser.parse(rawFeed, criteria);
        List<Earthquake> earthquakesToStore = parsedFeed.earthquakes();

        try {
            earthquakeRepository.deleteAllInBatch();
            List<Earthquake> savedEarthquakes = earthquakeRepository.saveAll(earthquakesToStore);
            log.info("Stored {} filtered earthquakes", savedEarthquakes.size());

            return FetchEarthquakesResponse.builder()
                    .fetchedCount(parsedFeed.totalFeatures())
                    .storedCount(savedEarthquakes.size())
                    .earthquakes(savedEarthquakes.stream().map(earthquakeMapper::toResponse).toList())
                    .build();
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("persisting earthquake data", exception);
        }
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!earthquakeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Earthquake", id);
        }

        try {
            earthquakeRepository.deleteById(id);
            log.info("Deleted earthquake with id {}", id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("deleting earthquake with id %d".formatted(id), exception);
        }
    }

}
