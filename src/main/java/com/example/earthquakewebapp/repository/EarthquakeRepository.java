package com.example.earthquakewebapp.repository;

import com.example.earthquakewebapp.entity.Earthquake;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EarthquakeRepository extends JpaRepository<Earthquake, Long> {
}
