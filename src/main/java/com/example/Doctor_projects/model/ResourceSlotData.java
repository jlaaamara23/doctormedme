package com.example.Doctor_projects.model;

import java.util.List;

public class ResourceSlotData {
    public String businessId;
    public String taxonomyId;
    public List<String> resourceId;
    public int duration;

    public ResourceSlotData(String businessId, String taxonomyId,
    		List<String> resourceId, int duration) {
        this.businessId = businessId;
        this.taxonomyId = taxonomyId;
        this.resourceId = resourceId;
        this.duration = duration;
    }
}

