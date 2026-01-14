package com.example.Doctor_projects.model;

public class ReserveRequest {
    public String businessId;
    public String taxonomyId;
    public String resourceId;
    public String date;    // 2025-12-31
    public String start;   // 09:50
    public int duration;
	
	public ReserveRequest(String businessId, String taxonomyId, String resourceId, String date, String start,
			int duration) {
		super();
		this.businessId = businessId;
		this.taxonomyId = taxonomyId;
		this.resourceId = resourceId;
		this.date = date;
		this.start = start;
		this.duration = duration;
	}
	public String getBusinessId() {
		return businessId;
	}
	public void setBusinessId(String businessId) {
		this.businessId = businessId;
	}
	public String getTaxonomyId() {
		return taxonomyId;
	}
	public void setTaxonomyId(String taxonomyId) {
		this.taxonomyId = taxonomyId;
	}
	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getStart() {
		return start;
	}
	public void setStart(String start) {
		this.start = start;
	}
	public int getDuration() {
		return duration;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}
    
}
