package com.example.pet_care.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestApiConfig {

    //TODO GET ME FROM APPLICATION PROPERTIES(!!!!)
    public static final String BASE_URL = "http://localhost:8081"; //no trailing slash

    @Bean
    @SuppressWarnings("removal")
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
