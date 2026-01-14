package com.example.Doctor_projects.model;
public class AvailableSlotDTO {
    public String start;      // ISO (2025-12-31T09:30:00Z)
    public String end;
    public String resourceId;
    public int duration;
	public String getStart() {
		return start;
	}
	public void setStart(String start) {
		this.start = start;
	}
	public String getEnd() {
		return end;
	}
	public void setEnd(String end) {
		this.end = end;
	}
	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public int getDuration() {
		return duration;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}
	public AvailableSlotDTO(String start, String end, String resourceId, int duration) {
		super();
		this.start = start;
		this.end = end;
		this.resourceId = resourceId;
		this.duration = duration;
	}
	public AvailableSlotDTO() {
	}
    
}
