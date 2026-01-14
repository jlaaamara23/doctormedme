package com.example.Doctor_projects.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.Doctor_projects.Services.AiService;
import com.example.Doctor_projects.model.AppointmentSuggestion;

@RestController
@CrossOrigin(origins = {
	    "http://localhost:5173",
	    "http://localhost:5174"
	})

@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private AiService aiService;

    
    @PostMapping("/message")
    public AppointmentSuggestion message(@RequestBody Map<String, String> body)
            throws Exception {

        String userText = body.get("text");

        if (userText == null || userText.isBlank()) {
            throw new IllegalArgumentException("Missing 'text' field in request body");
        }

        return aiService.getAiResponse(userText);
    }


    
    @PostMapping("/AIAssist")
    public ResponseEntity<Map<String, String>> messages(
            @RequestBody Map<String, String> body) {

        try {
            String text = body.get("text");

            if (text == null || text.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Empty input"));
            }

            String aiResponse = aiService.getAiResponses(text);

            return ResponseEntity.ok(
                    Map.of("message", aiResponse)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "AI service failed"));
        }
    }

}
