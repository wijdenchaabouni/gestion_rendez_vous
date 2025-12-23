package com.example.gestion_rendez_vous;

public class Availability {

    private int id;
    private int doctorId;
    private String date;
    private String startTime;
    private String endTime;

    // ✅ par défaut : NON réservé
    private boolean isBooked = false;

    private String doctorName;

    // ✅ Constructeur vide (SQLite / Cursor)
    public Availability() {}

    // ✅ Constructeur complet (optionnel mais utile)
    public Availability(int id, int doctorId, String date,
                        String startTime, String endTime,
                        boolean isBooked, String doctorName) {

        this.id = id;
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isBooked = isBooked;
        this.doctorName = doctorName;
    }

    // ---------------- GETTERS / SETTERS ----------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    // ✅ IMPORTANT : utilisé par l’adapter
    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
}
