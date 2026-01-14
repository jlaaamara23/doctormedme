package com.example.Doctor_projects.model;

import java.util.List;

public class FreeDay {
    public String date;
    public List<FreeSlot> freeSlots;

    public FreeDay(String date, List<FreeSlot> freeSlots) {
        this.date = date;
        this.freeSlots = freeSlots;
    }
    public String getDate() {
        return date;
    }

    public List<FreeSlot> getFreeSlots() {
        return freeSlots;
    }
}
