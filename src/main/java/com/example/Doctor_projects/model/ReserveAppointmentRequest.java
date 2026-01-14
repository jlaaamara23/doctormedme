package com.example.Doctor_projects.model;

public class ReserveAppointmentRequest {
    public String businessId;
    public String taxonomyId;
    public String resourceId;
    public String date;
    public String time;
    public Integer duration;
    
    // Add patient information fields
    public String patientName;      // e.g., "John"
    public String patientSurname;   // e.g., "Doe"
    public String patientPhone;     // e.g., "0503333985" (full number)
    public String patientEmail;     // e.g., "patient@email.com"
    public String patientIdNumber;   // Optional: ID number
    
    // Getters and Setters
    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }
    
    public String getTaxonomyId() { return taxonomyId; }
    public void setTaxonomyId(String taxonomyId) { this.taxonomyId = taxonomyId; }
    
    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getPatientSurname() { return patientSurname; }
    public void setPatientSurname(String patientSurname) { this.patientSurname = patientSurname; }
    
    public String getPatientPhone() { return patientPhone; }
    public void setPatientPhone(String patientPhone) { this.patientPhone = patientPhone; }
    
    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }
    
    public String getPatientIdNumber() { return patientIdNumber; }
    public void setPatientIdNumber(String patientIdNumber) { this.patientIdNumber = patientIdNumber; }
}