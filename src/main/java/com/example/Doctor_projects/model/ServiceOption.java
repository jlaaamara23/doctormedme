package com.example.Doctor_projects.model;
public class ServiceOption {

    private String taxonomyId;
    private String name;
    private int duration;

    public ServiceOption(String taxonomyId, String name, int duration) {
        this.taxonomyId = taxonomyId;
        this.name = name;
        this.duration = duration;
    }

    public String getTaxonomyId() {
        return taxonomyId;
    }

    public String getName() {
        return name;
    }

    public int getDuration() {
        return duration;
    }
}
