package com.example.earthquakewebapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EarthquakeWebAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(EarthquakeWebAppApplication.class, args);
    }
}
