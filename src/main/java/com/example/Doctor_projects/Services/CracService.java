package com.example.Doctor_projects.Services;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class CracService {

    private final WebClient webClient;

    public CracService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://cracslots.gbooking.ru")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String callCracApi(String jsonBody) {
        return webClient.post()
                .uri("/rpc")
                .bodyValue(jsonBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}