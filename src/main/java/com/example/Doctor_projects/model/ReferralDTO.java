package com.example.Doctor_projects.model;


import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReferralDTO {
    private Long id;
    private String type;
    private String patientName;
    private String gender;
    private String idNumber;
    private String insurance;
    private LocalDate birthDate;
    private String address;
    private String zipCode;
    private String phone;
    private String complaints;
    private String physicalExam;
    private String diagnosis;
    private LocalDateTime createdAt;
    private String date; // Formatted date string
    private String time; // Formatted time string

    // Constructors
    public ReferralDTO() {}

    public ReferralDTO(Referral referral) {
        this.id = referral.getId();
        this.type = referral.getType();
        this.patientName = referral.getPatientName();
        this.gender = referral.getGender();
        this.idNumber = referral.getIdNumber();
        this.insurance = referral.getInsurance();
        this.birthDate = referral.getBirthDate();
        this.address = referral.getAddress();
        this.zipCode = referral.getZipCode();
        this.phone = referral.getPhone();
        this.complaints = referral.getComplaints();
        this.physicalExam = referral.getPhysicalExam();
        this.diagnosis = referral.getDiagnosis();
        this.createdAt = referral.getCreatedAt();
        
        // Format date and time
        if (createdAt != null) {
            this.date = createdAt.toLocalDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            this.time = createdAt.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getInsurance() { return insurance; }
    public void setInsurance(String insurance) { this.insurance = insurance; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getComplaints() { return complaints; }
    public void setComplaints(String complaints) { this.complaints = complaints; }

    public String getPhysicalExam() { return physicalExam; }
    public void setPhysicalExam(String physicalExam) { this.physicalExam = physicalExam; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}

