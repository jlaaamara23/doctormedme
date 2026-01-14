package com.example.Doctor_projects.model;

import java.util.List;

public class ServiceInfo {

    public int duration;
    public String taxonomyId;
    public List<ResourceInfo> resources;

    // constructors
    public ServiceInfo() {}

    public ServiceInfo(int duration, String taxonomyId, List<ResourceInfo> resources) {
        this.duration = duration;
        this.taxonomyId = taxonomyId;
        this.resources = resources;
    }

    // getters & setters
    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getTaxonomyId() {
        return taxonomyId;
    }

    public void setTaxonomyId(String taxonomyId) {
        this.taxonomyId = taxonomyId;
    }

    public List<ResourceInfo> getResources() {
        return resources;
    }

    public void setResources(List<ResourceInfo> resources) {
        this.resources = resources;
    }
}

