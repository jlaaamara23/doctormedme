package com.example.Doctor_projects.model;

public class FreeSlot {
    public String start;
    public String end;

    public FreeSlot(String start, String end) {
        this.start = start;
        this.end = end;
    }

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
    
}
