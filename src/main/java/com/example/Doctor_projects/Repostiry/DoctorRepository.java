package com.example.Doctor_projects.Repostiry;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Doctor_projects.model.DoctorDto;



@Repository
public interface DoctorRepository extends JpaRepository<DoctorDto, Long> {

	Optional<DoctorDto> findByIdWork(String long1);

	Optional<DoctorDto> findByPhoneNumber(String trim);

}