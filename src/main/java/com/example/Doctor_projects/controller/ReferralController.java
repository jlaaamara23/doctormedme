package com.example.Doctor_projects.controller;

import com.example.Doctor_projects.Services.ReferralService;
import com.example.Doctor_projects.model.ReferralDTO;
import com.example.Doctor_projects.model.ReferralRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referrals")
@CrossOrigin(origins = {
	    "http://localhost:5173",
	    "http://localhost:5174"
	}) // Adjust if your frontend runs on different port
public class ReferralController {

    @Autowired
    private ReferralService referralService;

    @GetMapping
    public ResponseEntity<List<ReferralDTO>> getAllReferrals(
            @RequestParam(required = false) String search
    ) {
        try {
            List<ReferralDTO> referrals;
            if (search != null && !search.trim().isEmpty()) {
                referrals = referralService.searchReferrals(search);
            } else {
                referrals = referralService.getAllReferrals();
            }
            return ResponseEntity.ok(referrals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<ReferralDTO> createReferral(@RequestBody ReferralRequest request) {
        try {
            ReferralDTO createdReferral = referralService.createReferral(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdReferral);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReferralDTO> getReferralById(@PathVariable Long id) {
        try {
            ReferralDTO referral = referralService.getReferralById(id);
            return ResponseEntity.ok(referral);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReferral(@PathVariable Long id) {
        try {
            referralService.deleteReferral(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}


