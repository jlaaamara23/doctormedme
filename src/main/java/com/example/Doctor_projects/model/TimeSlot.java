package com.example.Doctor_projects.model;

public class TimeSlot {
    public String resourceId;
    public int start;   // minutes from midnight
    public int end;
    public TimeSlot() {}
	public TimeSlot(String resourceId, int start, int end) {
		super();
		this.resourceId = resourceId;
		this.start = start;
		this.end = end;
	}
	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public int getStart() {
		return start;
	}
	public void setStart(int start) {
		this.start = start;
	}
	public int getEnd() {
		return end;
	}
	public void setEnd(int end) {
		this.end = end;
	}
    
}
