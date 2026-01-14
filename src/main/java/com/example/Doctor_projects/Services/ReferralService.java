package com.example.Doctor_projects.Services;


import com.example.Doctor_projects.Repostiry.ReferralRepository;
import com.example.Doctor_projects.model.Referral;
import com.example.Doctor_projects.model.ReferralDTO;
import com.example.Doctor_projects.model.ReferralRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReferralService {

    @Autowired
    private ReferralRepository referralRepository;

    public List<ReferralDTO> getAllReferrals() {
        return referralRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ReferralDTO::new)
                .collect(Collectors.toList());
    }

    public List<ReferralDTO> searchReferrals(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllReferrals();
        }
        return referralRepository.searchReferrals(query.trim())
                .stream()
                .map(ReferralDTO::new)
                .collect(Collectors.toList());
    }

    public ReferralDTO createReferral(ReferralRequest request) {
        Referral referral = new Referral();
        
        referral.setType(request.getType());
        referral.setPatientName(request.getPatientName());
        referral.setGender(request.getGender());
        referral.setIdNumber(request.getIdNumber());
        referral.setInsurance(request.getInsurance());
        
        // Convert birthDate string to LocalDate
        if (request.getBirthDate() != null && !request.getBirthDate().isEmpty()) {
            try {
                LocalDate birthDate = LocalDate.parse(request.getBirthDate());
                referral.setBirthDate(birthDate);
            } catch (Exception e) {
                // Handle parsing error if needed
            }
        }
        
        referral.setAddress(request.getAddress());
        referral.setZipCode(request.getZipCode());
        referral.setPhone(request.getPhone());
        referral.setComplaints(request.getComplaints());
        referral.setPhysicalExam(request.getPhysicalExam());
        referral.setDiagnosis(request.getDiagnosis());

        Referral savedReferral = referralRepository.save(referral);
        return new ReferralDTO(savedReferral);
    }

    public ReferralDTO getReferralById(Long id) {
        Referral referral = referralRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Referral not found with id: " + id));
        return new ReferralDTO(referral);
    }

    public void deleteReferral(Long id) {
        if (!referralRepository.existsById(id)) {
            throw new RuntimeException("Referral not found with id: " + id);
        }
        referralRepository.deleteById(id);
    }
}

