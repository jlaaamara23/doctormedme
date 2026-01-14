package com.example.Doctor_projects.model;


import java.util.List;

public class SlotsByServiceResponse {

    private String businessId;
    private String taxonomyId;
    private int duration;
    private List<SlotWithDoctor> slots;

    public SlotsByServiceResponse(
            String businessId,
            String taxonomyId,
            int duration,
            List<SlotWithDoctor> slots
    ) {
        this.businessId = businessId;
        this.taxonomyId = taxonomyId;
        this.duration = duration;
        this.slots = slots;
    }

    public String getBusinessId() {
        return businessId;
    }

    public String getTaxonomyId() {
        return taxonomyId;
    }

    public int getDuration() {
        return duration;
    }

    public List<SlotWithDoctor> getSlots() {
        return slots;
    }
}
