package com.example.Doctor_projects.Services;



import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.Doctor_projects.model.DoctorDto;
import com.example.Doctor_projects.model.*;


@Service
public class DoctorService {
private List<DoctorDto> doctors = new ArrayList<>();
private Long nextId = 1L;

public DoctorDto createDoctor(DoctorCreateDto dto) {
	DoctorDto d=new DoctorDto();
	d.setFirstName(dto.getFirstName());
	d.setId(nextId++);
	d.setLastName(dto.getLastName());
	d.setPhoneNumber(dto.getPhoneNumber());
	d.setRating(dto.getRating());
	d.setSpecialization(dto.getSpecialization());
	d.setEmail(dto.getEmail());
	d.setYearsOfExperience(dto.getYearsOfExperience());
	doctors.add(d);
	return d;
}
public List<DoctorDto> getAllDoctors() {
	return new ArrayList<>(doctors);
}
public DoctorDto getDoctorById(Long id) {
	for(DoctorDto d:doctors) {
		if(d.getId().equals(id))
			return d;
	}
	return null;
	
}
public DoctorDto updateDoctor(Long id, DoctorCreateDto dto) {
	DoctorDto DoctorToUpdate = null;

    
    for (DoctorDto student : doctors) {
        if (student.getId().equals(id)) {
        	DoctorToUpdate = student;
            break;
        }
    }


    
    for (DoctorDto student : doctors) {
        if (!student.getId().equals(id) && student.getEmail().equalsIgnoreCase(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + dto.getEmail());
        }
    }

    DoctorToUpdate.setFirstName(dto.getFirstName());
    
    DoctorToUpdate.setLastName(dto.getLastName());
    DoctorToUpdate.setPhoneNumber(dto.getPhoneNumber());
    DoctorToUpdate.setRating(dto.getRating());
    DoctorToUpdate.setSpecialization(dto.getSpecialization());
    DoctorToUpdate.setEmail(dto.getEmail());
    DoctorToUpdate.setYearsOfExperience(dto.getYearsOfExperience());

    return DoctorToUpdate;
}
public void deleteDoctor(Long id) {
	for(DoctorDto b:doctors) {
		if(b.getId().equals(id))
			doctors.remove(b);
	}

	
}

public Map<String, List<DoctorDto>> getDoctorsBySpecializationMap(){
	List<DoctorDto> allDoctors = getAllDoctors();    
    return allDoctors.stream()
            .collect(Collectors.groupingBy(
                DoctorDto::getSpecialization,
                Collectors.toList()
            ));
	
}


}
