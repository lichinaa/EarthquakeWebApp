package com.example.earthquakewebapp.controller;

import com.example.earthquakewebapp.dto.response.EarthquakeResponse;
import com.example.earthquakewebapp.dto.response.FetchEarthquakesResponse;
import com.example.earthquakewebapp.service.EarthquakeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/earthquakes")
@RequiredArgsConstructor
@Tag(
        name = "Earthquakes",
        description = "Endpoints for fetching, listing, and managing earthquakes"
)
public class EarthquakeController {

    private final EarthquakeService earthquakeService;

    @GetMapping
    @Operation(
            summary = "List all stored earthquakes",
            description = "Returns all earthquakes currently stored in the database as filtered from the USGS feed."
    )
    public List<EarthquakeResponse> getAllEarthquakes() {
        return earthquakeService.getAllEarthquakes();
    }

    @PostMapping("/fetch")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Fetch and store latest earthquakes from USGS",
            description = """
                    Fetches the latest earthquake data from the USGS GeoJSON feed, \
                    applies magnitude and time filters, clears existing records, \
                    and stores the new filtered earthquakes in the database.
                    """
    )
    public FetchEarthquakesResponse fetchAndStoreEarthquakes() {
        return earthquakeService.fetchAndStoreEarthquakes();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete earthquake by id",
            description = "Deletes a single stored earthquake identified by its id."
    )
    public void deleteEarthquake(@PathVariable Long id) {
        earthquakeService.deleteById(id);
    }
}
