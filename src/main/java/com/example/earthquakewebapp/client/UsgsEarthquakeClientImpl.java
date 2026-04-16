package com.example.earthquakewebapp.client;

import com.example.earthquakewebapp.config.EarthquakeProperties;
import com.example.earthquakewebapp.exception.ExternalApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class UsgsEarthquakeClientImpl implements UsgsEarthquakeClient {

    private final WebClient webClient;
    private final EarthquakeProperties earthquakeProperties;

    public UsgsEarthquakeClientImpl(WebClient webClient, EarthquakeProperties earthquakeProperties) {
        this.webClient = webClient;
        this.earthquakeProperties = earthquakeProperties;
    }

    @Override
    public String fetchEarthquakesFeed() {
        try {
            log.info("Fetching earthquake data from USGS feed: {}", earthquakeProperties.feedUrl());
            return webClient.get()
                    .uri(earthquakeProperties.feedUrl())
                    .retrieve()
                    .bodyToMono(String.class)
                    .onErrorResume(WebClientResponseException.class,
                            exception -> Mono.error(new ExternalApiException(exception.getStatusCode().value(), exception)))
                    .blockOptional()
                    .orElseThrow(ExternalApiException::new);
        } catch (ExternalApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ExternalApiException(exception);
        }
    }
}
