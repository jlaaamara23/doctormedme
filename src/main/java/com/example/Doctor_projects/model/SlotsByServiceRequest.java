package com.example.Doctor_projects.model;

public record SlotsByServiceRequest(
        String businessId,
        String taxonomyId,
        int duration
) {}