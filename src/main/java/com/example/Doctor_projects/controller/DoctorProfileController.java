package com.example.Doctor_projects.controller;


import com.example.Doctor_projects.Services.DoctorProfileService;
import com.example.Doctor_projects.model.DoctorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.example.Doctor_projects.Services.DoctorProfileService;
import com.example.Doctor_projects.model.DoctorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174"
})
@RequestMapping("/api/doctor-profile")
public class DoctorProfileController {

    @Autowired
    private DoctorProfileService service;

    @GetMapping
    public ResponseEntity<DoctorDto> getProfile(
            @RequestParam(required = false) String idWork,
            @RequestParam(required = false) String phoneNumber) {
        System.out.println("=== Profile GET Request ===");
        System.out.println("Requested idWork: " + idWork);
        System.out.println("Requested phoneNumber: " + phoneNumber);
        
        DoctorDto profile;
        if ((idWork != null && !idWork.trim().isEmpty()) || 
            (phoneNumber != null && !phoneNumber.trim().isEmpty())) {
            // Get profile for specific doctor by idWork OR phoneNumber
            System.out.println("Fetching profile by idWork or phoneNumber");
            profile = service.getProfileByIdWorkOrPhone(idWork, phoneNumber);
            System.out.println("Profile found: " + (profile != null && profile.getFirstName() != null ? "Yes" : "No"));
            if (profile != null && profile.getFirstName() != null) {
                System.out.println("Profile name: " + profile.getFirstName() + " " + profile.getLastName());
            }
        } else {
            // Get first doctor (fallback)
            System.out.println("No idWork or phoneNumber provided, getting first doctor");
            profile = service.getProfile();
        }
        // Clear ID before sending to frontend (user doesn't want ID)
        profile.setIdWork(null);
        return ResponseEntity.ok(profile);
    }

    @PostMapping
    public ResponseEntity<DoctorDto> saveProfile(
            @RequestBody DoctorDto dto, 
            @RequestParam(required = false) String idWork,
            @RequestParam(required = false) String phoneNumber) {
        System.out.println("=== Profile SAVE Request ===");
        System.out.println("idWork: " + idWork);
        System.out.println("phoneNumber: " + phoneNumber);
        
        // Ensure idWork is not set from frontend data
        dto.setIdWork(null); // Clear idWork from request body
        DoctorDto saved = service.saveProfile(dto, idWork, phoneNumber);
        // Clear ID before sending response
        saved.setIdWork(null);
        return ResponseEntity.ok(saved);
    }
}

