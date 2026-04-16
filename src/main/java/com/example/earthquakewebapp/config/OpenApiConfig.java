package com.example.earthquakewebapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI earthquakeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Earthquake API")
                        .version("1.0")
                        .description("API for fetching and managing earthquake data from USGS"));
    }
}

