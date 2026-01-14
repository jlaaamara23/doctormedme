package com.example.Doctor_projects.model;

import java.util.List;

public class AppointmentSuggestion {

    private String specialty;
    private List<SuggestedSlot> suggestions;

    public AppointmentSuggestion(String specialty, List<SuggestedSlot> suggestions) {
        this.specialty = specialty;
        this.suggestions = suggestions;
    }

    public String getSpecialty() { return specialty; }
    public List<SuggestedSlot> getSuggestions() { return suggestions; }
}
