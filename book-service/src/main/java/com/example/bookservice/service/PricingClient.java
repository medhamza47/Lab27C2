package com.example.bookservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PricingClient {
    private final RestTemplate http;
    private final String baseUrl;

    public PricingClient(RestTemplateBuilder builder, @Value("${pricing.base-url}") String baseUrl) {
        this.http = builder.setConnectTimeout(Duration.ofSeconds(1))
            .setReadTimeout(Duration.ofSeconds(2)).build();
        this.baseUrl = baseUrl;
    }

    @Retry(name = "pricing", fallbackMethod = "fallback")
    @CircuitBreaker(name = "pricing")
    public double price(long bookId, boolean forceFailure) {
        Double price = http.getForObject(baseUrl + "/api/prices/{id}?fail={fail}",
            Double.class, bookId, forceFailure);
        return price == null ? 0.0 : price;
    }

    public double fallback(long bookId, boolean forceFailure, RuntimeException exception) {
        return 0.0;
    }
}
