package com.example.Doctor_projects.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Doctor_projects.Services.AppointmentService;
import com.example.Doctor_projects.Services.CracService;
import com.example.Doctor_projects.Services.ExternalMedMeApiService;
import com.example.Doctor_projects.model.AppointmentSuggestion;
import com.example.Doctor_projects.model.ConfirmAppointmentRequest;
import com.example.Doctor_projects.model.FreeDay;
import com.example.Doctor_projects.model.ReserveAppointmentRequest;
import com.example.Doctor_projects.model.ReserveRequest;
import com.example.Doctor_projects.model.ResourceDto;
import com.example.Doctor_projects.model.ServiceOption;
import com.example.Doctor_projects.model.SlotsByServiceRequest;
import com.example.Doctor_projects.model.SlotsByServiceResponse;
import com.example.Doctor_projects.model.SlotsContextResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.example.Doctor_projects.model.SlotWithDoctor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;

@RestController
@CrossOrigin(origins = {
	    "http://localhost:5173",
	    "http://localhost:5174"
	})
@RequestMapping("/api/appointment")
public class AppointmentController {

    private final AppointmentService service;
    private final ExternalMedMeApiService medme;
    private final CracService cracService;
    
    // Map business ID to specialty name (for getFreeResourcesByDate which expects specialty)
    private static final Map<String, String> BUSINESS_ID_TO_SPECIALTY = new HashMap<>();
    static {
        BUSINESS_ID_TO_SPECIALTY.put("4000000008542", "גסטרואנטרולוגיה");
        BUSINESS_ID_TO_SPECIALTY.put("4000000008541", "קרדיולוגיה");
        BUSINESS_ID_TO_SPECIALTY.put("4000000008543", "נוירולוגיה");
    }
    
    public AppointmentController(CracService cracService, AppointmentService service, ExternalMedMeApiService medme) {
        this.service = service;
        this.medme = medme;
        this.cracService = cracService;
    }

    @PostMapping("/test-extract")
    public List<String> testExtract(@RequestBody Map<String, String> body) throws Exception {
        String specialty = body.get("specialty");
        if (specialty == null || specialty.isBlank()) {
            throw new RuntimeException("Missing specialty");
        }
        return medme.extractFromMap(specialty.trim());
    }

    @PostMapping("/slots")
    public SlotsContextResponse getSlots(@RequestBody Map<String, String> body) throws Exception {
        return medme.getSlotsContextFromAi(body.get("specialty"));
    }
    
    @PostMapping("/slots/by-service")
    public SlotsByServiceResponse slotsByService(@RequestBody SlotsByServiceRequest req) throws Exception {
        return medme.getSlotsByService(
                req.businessId(),
                req.taxonomyId(),
                req.duration()
        );
    }

    @PostMapping("/free-by-date")
    public String freeByDate(@RequestBody Map<String, String> body) throws Exception {
        return medme.getFreeResourcesByDate(body.get("specialty"));
    }
    
    

@PostMapping("/reserve")
public String reserveAndConfirm(@RequestBody ReserveAppointmentRequest req) {
    try {
        String isoStart = req.date + "T" + req.time + ":00Z";

        
        String resourceId;
        
        if (req.resourceId != null && !req.resourceId.isEmpty()) {
            // Use the doctor ID that the user selected
            resourceId = req.resourceId;
        } else {
            
            String specialtyName = BUSINESS_ID_TO_SPECIALTY.getOrDefault(
                req.businessId, 
                "גסטרואנטרולוגיה"
            );
            String cracResponse = medme.getFreeResourcesByDate(specialtyName);
            resourceId = medme.chooseFreeDoctor(cracResponse, req.duration);
        }

       
        String reserveResponse;
        try {
            
            reserveResponse = medme.reserveAppointment(
                req.businessId,
                req.taxonomyId,
                resourceId,  
                req.duration,
                isoStart,
                req  
            );
        } catch (NoSuchMethodError | Exception e) {
            
            reserveResponse = medme.reserveAppointment(
                req.businessId,
                req.taxonomyId,
                resourceId,  
                req.duration,
                isoStart
            );
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(reserveResponse);

        if (root.has("error")) {
            return reserveResponse;
        }

        String appointmentId = root.path("result").path("appointment").path("id").asText();

        if (appointmentId == null || appointmentId.isEmpty()) {
            return "{\"error\":\"Appointment ID missing\"}";
        }

        
        String clientId = medme.ensureClient(req.businessId, req);

        
        String confirmResponse = medme.confirmAppointment(appointmentId, clientId);
        
        
        JsonNode confirmRoot = mapper.readTree(confirmResponse);
        if (confirmRoot.has("error")) {
            return confirmResponse;
        }
        
        return confirmResponse;

    } catch (Exception e) {
        return "{\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}";
    }
}

    @PostMapping("/confirm")
    public String confirm(@RequestBody ConfirmAppointmentRequest req) {
        return medme.confirmAppointment(req.appointmentId, req.clientId);
    }

    @PostMapping("/suggest")
    public AppointmentSuggestion suggest(@RequestBody Map<String, String> body) throws Exception {
        String specialty = body.get("specialty");
        return medme.suggestAppointment(specialty);
    }
    
    @GetMapping("/services")
    public List<ServiceOption> services(@RequestParam String specialty) throws Exception {
        return medme.getServices(specialty);
    }

    @GetMapping("/resources")
    public List<ResourceDto> resources(
            @RequestParam String businessId,
            @RequestParam String taxonomyId
    ) throws Exception {
        return medme.getResources(businessId, taxonomyId);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("error", "Internal server error: " + e.getMessage()));
    }
}

