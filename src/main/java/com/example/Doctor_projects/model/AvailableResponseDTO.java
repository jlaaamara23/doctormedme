package com.example.Doctor_projects.model;

import java.util.List;

public class AvailableResponseDTO {
	String doctorId;
    String taxonomyId;
    List<SlotDTO> slots;
	public AvailableResponseDTO(String doctorId, String taxonomyId, List<SlotDTO> slots) {
		super();
		this.doctorId = doctorId;
		this.taxonomyId = taxonomyId;
		this.slots = slots;
	}
	public String getDoctorId() {
		return doctorId;
	}
	public void setDoctorId(String doctorId) {
		this.doctorId = doctorId;
	}
	public String getTaxonomyId() {
		return taxonomyId;
	}
	public void setTaxonomyId(String taxonomyId) {
		this.taxonomyId = taxonomyId;
	}
	public List<SlotDTO> getSlots() {
		return slots;
	}
	public void setSlots(List<SlotDTO> slots) {
		this.slots = slots;
	}
    

}
