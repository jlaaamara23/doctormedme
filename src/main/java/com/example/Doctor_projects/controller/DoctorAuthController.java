package com.example.Doctor_projects.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Doctor_projects.Repostiry.DoctorRepository;
import com.example.Doctor_projects.Services.ExternalMedMeApiService;
import com.example.Doctor_projects.model.DoctorDto;
import com.example.Doctor_projects.model.LoginReq;
import com.example.Doctor_projects.model.ServiceOption;
@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(originPatterns = "http://localhost:517*")
public class DoctorAuthController {

    private final DoctorRepository doctorRepository;
    private final ExternalMedMeApiService api;

    public DoctorAuthController(DoctorRepository doctorRepository,
                                ExternalMedMeApiService api) {
        this.doctorRepository = doctorRepository;
        this.api = api;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {

        DoctorDto doctor = doctorRepository
                .findByIdWork(req.getIdWork())
                .orElse(null);

        if (doctor == null) {
            return ResponseEntity.badRequest().body("Account not found");
        }

        if (!doctor.getPhoneNumber().equals(req.getPhoneNumber())) {
            return ResponseEntity.badRequest().body("Wrong phone number");
        }

        return ResponseEntity.ok(doctor);
    }

    @GetMapping("/slots")
    public ResponseEntity<String> getSlots(
            @RequestParam String businessId,
            @RequestParam String resourceId,
            @RequestParam String taxonomyId,
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam int duration
    ) {
        return ResponseEntity.ok(
                api.getSlots(businessId, resourceId, taxonomyId, from, to, duration)
        );
    }

    @GetMapping("/network")
    public ResponseEntity<String> getNetwork() {
        return ResponseEntity.ok(api.getNetworkData());
    }

    @GetMapping("/by-specialty")
    public ResponseEntity<?> getServices(@RequestParam String specialty) {
        try {
            return ResponseEntity.ok(
                    api.getServiceOptionsForSpecialty(specialty)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    @GetMapping("/business/profile")
    public ResponseEntity<String> getBusinessProfile() {
        return ResponseEntity.ok(
                api.getBusinessProfileById("4000000008543")
        );
    }

    @GetMapping("/services")
    public Map<String, Map<String, Map<String, Object>>> getServices() throws Exception {
        return api.getServicesBySpecialty();
    }
}
