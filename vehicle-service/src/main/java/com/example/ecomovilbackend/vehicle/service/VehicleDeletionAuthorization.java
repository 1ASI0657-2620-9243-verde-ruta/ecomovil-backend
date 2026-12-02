package com.example.ecomovilbackend.vehicle.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;

@Service
public class VehicleDeletionAuthorization {
    private final RestClient iam;

    public VehicleDeletionAuthorization(@Value("${IAM_SERVICE_URL:http://localhost:8086}") String iamUrl) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(3));
        iam = RestClient.builder().baseUrl(iamUrl).requestFactory(factory).build();
    }

    public HttpStatus check(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")
                || authorization.length() != 50) {
            return HttpStatus.UNAUTHORIZED;
        }
        try {
            return iam.get().uri("/internal/auth/vehicle-deletion")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .exchange((request, response) -> switch (response.getStatusCode().value()) {
                        case 204 -> HttpStatus.NO_CONTENT;
                        case 403 -> HttpStatus.FORBIDDEN;
                        default -> HttpStatus.SERVICE_UNAVAILABLE;
                    });
        } catch (RestClientException unavailable) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }
}
