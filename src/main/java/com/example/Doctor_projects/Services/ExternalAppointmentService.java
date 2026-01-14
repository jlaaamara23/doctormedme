package com.example.Doctor_projects.Services;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ExternalAppointmentService {

    @Autowired
    private WebClient webClient;

    public String getAvailableSlots(String clinicId) {
        Map<String, Object> body = Map.of(
                "method", "appointment.get_available_slots",
                "params", Map.of("clinic_id", clinicId)
        );
        return webClient
                .post()
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    public String bookSlot(String slotId, String doctorId) {
        Map<String, Object> body = Map.of(
                "method", "appointment.book_slot",
                "params", Map.of(
                        "slot_id", slotId,
                        "doctor_id", doctorId
                )
        );
        return webClient
                .post()
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}