package com.example.Doctor_projects.Repostiry;

import com.example.Doctor_projects.model.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralRepository extends JpaRepository<Referral, Long> {
    
    @Query("SELECT r FROM Referral r WHERE " +
           "LOWER(r.patientName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "r.idNumber LIKE CONCAT('%', :query, '%') OR " +
           "LOWER(r.type) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Referral> searchReferrals(@Param("query") String query);
    
    List<Referral> findAllByOrderByCreatedAtDesc();
}

