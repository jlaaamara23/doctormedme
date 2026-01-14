package com.example.Doctor_projects.model;

public record SlotRequest(
        String businessId,
        String taxonomyId,
        String resourceId,
        int duration
) {}
