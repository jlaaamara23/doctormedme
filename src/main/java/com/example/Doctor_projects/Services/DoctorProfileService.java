package com.example.Doctor_projects.Services;


import com.example.Doctor_projects.Repostiry.DoctorRepository;
import com.example.Doctor_projects.model.DoctorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class DoctorProfileService {

    @Autowired
    private DoctorRepository repository;

    public DoctorDto getProfile() {
        
        return repository.findAll().stream()
                .findFirst()
                .orElse(new DoctorDto()); 
    }

    public DoctorDto getProfileByIdWork(String idWork) {
        System.out.println("Service: Looking for doctor with idWork: " + idWork);
        
        Optional<DoctorDto> doctorOpt = repository.findByIdWork(idWork);
        if (doctorOpt.isPresent()) {
            DoctorDto doctor = doctorOpt.get();
            System.out.println("Service: Found doctor: " + doctor.getFirstName() + " " + doctor.getLastName());
            System.out.println("Service: Doctor idWork: " + doctor.getIdWork());
            return doctor;
        }
        System.out.println("Service: No doctor found with idWork: " + idWork);
        
        return new DoctorDto();
    }

    public DoctorDto getProfileByIdWorkOrPhone(String idWork, String phoneNumber) {
        System.out.println("Service: Looking for doctor with idWork: " + idWork + " OR phoneNumber: " + phoneNumber);
        
        
        if (idWork != null && !idWork.trim().isEmpty()) {
            Optional<DoctorDto> doctorOpt = repository.findByIdWork(idWork.trim());
            if (doctorOpt.isPresent()) {
                DoctorDto doctor = doctorOpt.get();
                System.out.println("Service: Found doctor by idWork: " + doctor.getFirstName() + " " + doctor.getLastName());
                return doctor;
            }
        }
        
        
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            Optional<DoctorDto> doctorOpt = repository.findByPhoneNumber(phoneNumber.trim());
            if (doctorOpt.isPresent()) {
                DoctorDto doctor = doctorOpt.get();
                System.out.println("Service: Found doctor by phoneNumber: " + doctor.getFirstName() + " " + doctor.getLastName());
                return doctor;
            }
        }
        
        System.out.println("Service: No doctor found with idWork: " + idWork + " or phoneNumber: " + phoneNumber);
       
        return new DoctorDto();
    }

    public DoctorDto saveProfile(DoctorDto dto, String idWork, String phoneNumber) {
        
        DoctorDto doctor = null;
        
        
        if (idWork != null && !idWork.trim().isEmpty()) {
            Optional<DoctorDto> doctorOpt = repository.findByIdWork(idWork.trim());
            if (doctorOpt.isPresent()) {
                doctor = doctorOpt.get();
                System.out.println("Service: Found doctor by idWork for update: " + doctor.getFirstName());
            }
        }
        
        
        if (doctor == null && phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            Optional<DoctorDto> doctorOpt = repository.findByPhoneNumber(phoneNumber.trim());
            if (doctorOpt.isPresent()) {
                doctor = doctorOpt.get();
                System.out.println("Service: Found doctor by phoneNumber for update: " + doctor.getFirstName());
            }
        }
        
        
        if (doctor == null) {
            doctor = new DoctorDto();
           
            if (idWork != null && !idWork.trim().isEmpty()) {
                doctor.setIdWork(idWork);
            }
            System.out.println("Service: Creating new doctor profile");
        }
        
        doctor.setFirstName(dto.getFirstName());
        doctor.setLastName(dto.getLastName());
        doctor.setEmail(dto.getEmail());
        doctor.setSpecialization(dto.getSpecialization());
        doctor.setPhoneNumber(dto.getPhoneNumber());
        doctor.setYearsOfExperience(dto.getYearsOfExperience());
        
        DoctorDto saved = repository.save(doctor);
        return saved;
    }
}

