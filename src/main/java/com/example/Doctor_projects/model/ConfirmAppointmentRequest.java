package com.example.Doctor_projects.model;

public class ConfirmAppointmentRequest {
    public String appointmentId;
    public String clientId;
	public ConfirmAppointmentRequest(String appointmentId, String clientId) {
		super();
		this.appointmentId = appointmentId;
		this.clientId = clientId;
	}
	public String getAppointmentId() {
		return appointmentId;
	}
	public void setAppointmentId(String appointmentId) {
		this.appointmentId = appointmentId;
	}
	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
    
}

