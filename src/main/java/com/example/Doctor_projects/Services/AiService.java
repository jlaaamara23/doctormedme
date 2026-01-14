package com.example.Doctor_projects.Services;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.Doctor_projects.model.AppointmentSuggestion;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class AiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ExternalMedMeApiService medme;
    public AiService(ExternalMedMeApiService medme) {
    	this.medme=medme;
    }
    public AppointmentSuggestion getAiResponse(String userInput) throws Exception {

        String url = "http://localhost:5003/predict";

        Map<String, String> body = Map.of("text", userInput);

        Map<String, Object> response =
                restTemplate.postForObject(url, body, Map.class);

        if (response == null || response.isEmpty()) {
            throw new RuntimeException("Empty AI response");
        }

        Object rawSpecialty = response.get("specialty");

        if (rawSpecialty == null) {
            throw new RuntimeException("AI response missing specialty");
        }

        String label = rawSpecialty.toString().toLowerCase();

        // ✅ KEEP YOUR EXISTING LOGIC (UNCHANGED)
        if (label.contains("gastro")) {
            label = "גסטרואנטרולוגיה";
        }
        else if (label.contains("neuro")) {
            label = "נוירולוגיה";
        }
        else if (label.contains("cardio")) {
            label = "קרדיולוגיה";
        }
        else if (label.contains("ortho")) {
            label = "אורתופדיה";
        }
        else if (
            label.contains("pulmon") ||
            label.contains("lung") ||
            label.contains("respir")
        ) {
            label = "רפואת ריאות";
        }
        else {
            throw new IllegalArgumentException("Unsupported specialty: " + label);
        }

        return medme.suggestAppointment(label);
    }



    public String getAiResponses(String userInput) {
        String url = "http://localhost:5003/predict_merge";

        Map<String, String> body = Map.of("text", userInput);

        Map response = restTemplate.postForObject(url, body, Map.class);

        String disease = (String) response.get("disease");

        Object prediction = response.get("prediction");
        Object riskScore = response.get("risk_score");

        if (prediction != null)
            return disease + " → prediction: " + prediction;

        if (riskScore != null)
            return disease + " → risk score: " + riskScore;

        return "Unknown output";
    }

}
