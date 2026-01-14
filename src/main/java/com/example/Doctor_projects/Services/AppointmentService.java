package com.example.Doctor_projects.Services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;

@Service
public class AppointmentService {

	    private final RestTemplate restTemplate;
	    private final ExternalMedMeApiService medme;
	    private final ObjectMapper objectMapper;

	    public AppointmentService(RestTemplate restTemplate,
	                              ExternalMedMeApiService medme, 
	                              ObjectMapper objectMapper) {
	        this.restTemplate=restTemplate;
	        this.medme = medme;
	        this.objectMapper = objectMapper;
	    }

	    

    private static final Map<String, String> AI_TO_HEBREW_MAP = Map.of(
        "cardiology", "קרדיולוגיה",
        "neurology", "נוירולוגיה"
    );

   
    private String extractName(String profileJson) throws Exception {
        JsonNode root = objectMapper.readTree(profileJson);
        String rawName = root.at("/result/business/general_info/name").asText();
        return rawName.replaceAll("^[0-9\\s\\-]*", "").trim();
    }
    private String findFirstFreeDoctor(String freeJson) throws Exception {

        JsonNode root = objectMapper.readTree(freeJson);
        JsonNode freeArray = root.at("/result/Free");

        if (freeArray.isArray() && freeArray.size() > 0) {
            return freeArray.get(0).get("resource").asText();
        }

        throw new RuntimeException("No free doctors found");
    }

}
