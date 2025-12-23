package com.example.gestion_rendez_vous;

public class PatientWithAppointment {

    // Nouveaux champs orientés objet (utilisés par getAllPatientsWithNextAppointment)
    private User patientUser;
    private Appointment nextAppointment;
    private Doctor doctor;

    // Anciens champs plats (conservés pour la rétrocompatibilité)
    private int patientId;
    private String patientName;
    private String patientEmail;
    private int appointmentId;
    private String appointmentDate;
    private String appointmentTime;
    private String appointmentService;
    private String doctorName;


    // =========================================================================
    // NOUVEAU CONSTRUCTEUR REQUIS pour DatabaseHelper.getAllPatientsWithNextAppointment()
    // =========================================================================
    public PatientWithAppointment(User patientUser) {
        this.patientUser = patientUser;
        // Les autres objets (RV/Docteur) sont initialisés à null par défaut
    }


    // =========================================================================
    // ANCIEN CONSTRUCTEUR (requis par l'ancienne méthode de recherche)
    // =========================================================================
    public PatientWithAppointment(int patientId, String patientName, String patientEmail, int appointmentId, String appointmentDate, String appointmentTime, String appointmentService, String doctorName) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.appointmentService = appointmentService;
        this.doctorName = doctorName;

        // Initialiser l'objet User pour la cohérence
        this.patientUser = new User(patientId, patientName, patientEmail, "patient");
    }

    // =========================================================================
    // SETTERS REQUIS par DatabaseHelper
    // =========================================================================
    public void setNextAppointment(Appointment nextAppointment) {
        this.nextAppointment = nextAppointment;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    // =========================================================================
    // GETTERS
    // =========================================================================

    // Les Getters utilisent l'objet User pour la fiabilité
    public int getPatientId() {
        return patientUser != null ? patientUser.getId() : this.patientId;
    }

    public String getPatientName() {
        return patientUser != null ? patientUser.getName() : this.patientName;
    }

    public String getPatientEmail() {
        return patientUser != null ? patientUser.getEmail() : this.patientEmail;
    }

    // Le getter clé : retourne l'objet RV
    public Appointment getNextAppointment() {
        if (nextAppointment != null) {
            return nextAppointment;
        }
        // Tentative de créer l'objet RV à partir des champs plats pour la compatibilité
        if (appointmentId != 0) {
            Appointment appointment = new Appointment();
            appointment.setId(appointmentId);
            appointment.setDate(appointmentDate);
            appointment.setTime(appointmentTime);
            appointment.setService(appointmentService);
            appointment.setDoctorName(doctorName);
            return appointment;
        }
        return null;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    // Vous n'avez plus besoin des getters plats (getAppointmentDate, getAppointmentTime)
    // car ils sont remplacés par getNextAppointment().getDate()
}