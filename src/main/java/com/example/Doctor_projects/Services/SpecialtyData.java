package com.example.Doctor_projects.Services;

import java.util.List;

public class SpecialtyData {
	String businessId;
    String taxonomyId;
    List<String> resourceIds;
    int duration;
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
	public List<String> getResourceIds() {
		return resourceIds;
	}
	public void setResourceIds(List<String> resourceIds) {
		this.resourceIds = resourceIds;
	}
	public int getDuration() {
		return duration;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}
	public SpecialtyData(String businessId, String taxonomyId, List<String> resourceIds, int duration) {
		super();
		this.businessId = businessId;
		this.taxonomyId = taxonomyId;
		this.resourceIds = resourceIds;
		this.duration = duration;
	}
	public SpecialtyData() {
		// TODO Auto-generated constructor stub
	}
    
}
