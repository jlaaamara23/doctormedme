package com.example.Doctor_projects.model;

import java.util.List;
public class SlotsContextResponse {

    private String businessId;
    private String taxonomyId;
    private String resourceId;
    private int duration;
    private List<FreeDay> freeDays;

    public SlotsContextResponse(
            String businessId,
            String taxonomyId,
            String resourceId,
            int duration,
            List<FreeDay> freeDays
    ) {
        this.businessId = businessId;
        this.taxonomyId = taxonomyId;
        this.resourceId = resourceId;
        this.duration = duration;
        this.freeDays = freeDays;
    }

    public String getBusinessId() {
        return businessId;
    }

    public String getTaxonomyId() {
        return taxonomyId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public int getDuration() {
        return duration;
    }

    public List<FreeDay> getFreeDays() {
        return freeDays;
    }
}
