package com.example.gestion_rendez_vous;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Appointment {
    private int id;
    private int patientId;
    private int doctorId;
    private String patientName; // CHAMP AJOUTÉ

    private String service;
    private String date;
    private String time;
    private String status;
    private String notes;
    private String doctorName;
    private String createdAt;
    private String updatedAt;

    // Constantes pour les statuts
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_COMPLETED = "completed";

    // Format de date pour la base de données/interne
    private static final SimpleDateFormat DB_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    // --- Constructeurs ---

    public Appointment() {
        this.status = STATUS_PENDING;
        String now = DB_DATE_FORMAT.format(new Date());
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Appointment(int patientId, String service, String date, String time) {
        this.patientId = patientId;
        this.service = service;
        this.date = date;
        this.time = time;
        this.doctorId = 1;
        this.status = STATUS_PENDING;
        String now = DB_DATE_FORMAT.format(new Date());
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Appointment(int patientId, int doctorId, String service, String date, String time, String status, String notes, String doctorName) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.service = service;
        this.date = date;
        this.time = time;
        this.status = (status != null) ? status : STATUS_PENDING;
        this.notes = notes;
        this.doctorName = doctorName;
        String now = DB_DATE_FORMAT.format(new Date());
        this.createdAt = now;
        this.updatedAt = now;
    }

    // --- Getters et Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    // GETTER ET SETTER AJOUTÉS
    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        setUpdatedAt(DB_DATE_FORMAT.format(new Date()));
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // --- Méthodes utilitaires (inchangées) ---

    public boolean isPending() {
        return STATUS_PENDING.equals(this.status);
    }

    public boolean isConfirmed() {
        return STATUS_CONFIRMED.equals(this.status);
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(this.status);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(this.status);
    }

    public String getDateTime() {
        return date + " " + time;
    }

    public String getFormattedDateTime() {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE d MMMM yyyy 'à' HH'h'mm", Locale.getDefault());
            Date dateTime = inputFormat.parse(date + " " + time);
            return outputFormat.format(dateTime);
        } catch (Exception e) {
            return date + " à " + time;
        }
    }

    public String getStatusColor() {
        switch (status) {
            case STATUS_PENDING:
                return "#FFA500";
            case STATUS_CONFIRMED:
                return "#4CAF50";
            case STATUS_CANCELLED:
                return "#F44336";
            case STATUS_COMPLETED:
                return "#2196F3";
            default:
                return "#757575";
        }
    }

    public String getStatusText() {
        switch (status) {
            case STATUS_PENDING:
                return "En attente";
            case STATUS_CONFIRMED:
                return "Confirmé";
            case STATUS_CANCELLED:
                return "Annulé";
            case STATUS_COMPLETED:
                return "Terminé";
            default:
                return "Inconnu";
        }
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", patientId=" + patientId +
                ", doctorId=" + doctorId +
                ", service='" + service + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", status='" + status + '\'' +
                ", doctorName='" + (doctorName != null ? doctorName : "Non spécifié") + '\'' +
                '}';
    }

    public boolean isPastAppointment() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date appointmentDate = sdf.parse(date + " " + time);
            Date now = new Date();
            return appointmentDate.before(now);
        } catch (Exception e) {
            return false;
        }
    }
}
