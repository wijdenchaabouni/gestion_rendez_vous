package com.example.gestion_rendez_vous;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Imports des classes de modèles (assurez-vous que ces classes existent dans le bon package)
import com.example.gestion_rendez_vous.User;
import com.example.gestion_rendez_vous.Doctor;
import com.example.gestion_rendez_vous.Appointment;
import com.example.gestion_rendez_vous.Availability;
import com.example.gestion_rendez_vous.PatientWithAppointment;


public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "HospitalDB";
    private static final int DATABASE_VERSION = 1;
    private static final String DB_DATETIME_FORMAT = "yyyy-MM-dd HH:mm";

    private static final String TABLE_USERS = "users";
    private static final String TABLE_DOCTORS = "doctors";
    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String TABLE_AVAILABILITIES = "availabilities";

    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_USER_TYPE = "user_type";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_HEALTH_STATUS = "health_status";

    private static final String COLUMN_DOCTOR_ID = "doctor_id";
    private static final String COLUMN_DOCTOR_NAME = "doctor_name";
    private static final String COLUMN_SPECIALTY = "specialty";
    private static final String COLUMN_PHONE = "phone";

    private static final String COLUMN_APPOINTMENT_ID = "appointment_id";
    private static final String COLUMN_PATIENT_ID = "patient_id_fk";
    private static final String COLUMN_DOCTOR_ID_FK = "doctor_id_fk";
    private static final String COLUMN_SERVICE = "service";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_TIME = "time";
    private static final String COLUMN_NOTES = "notes";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_CREATED_AT = "created_at";

    // Constantes de COLONNES AVAILABILITIES
    private static final String COLUMN_AVAILABILITY_ID = "availability_id";
    private static final String COLUMN_AVAILABILITY_DATE = "date";
    private static final String COLUMN_START_TIME = "start_time";
    private static final String COLUMN_END_TIME = "end_time";
    private static final String COLUMN_IS_BOOKED = "is_booked";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_USER_TYPE + " TEXT," // 'patient' ou 'admin'
                + COLUMN_AGE + " INTEGER DEFAULT 0,"
                + COLUMN_HEALTH_STATUS + " TEXT DEFAULT ''"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_DOCTORS_TABLE = "CREATE TABLE " + TABLE_DOCTORS + "("
                + COLUMN_DOCTOR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_DOCTOR_NAME + " TEXT,"
                + COLUMN_SPECIALTY + " TEXT,"
                + COLUMN_PHONE + " TEXT"
                + ")";
        db.execSQL(CREATE_DOCTORS_TABLE);

        String CREATE_AVAILABILITIES_TABLE = "CREATE TABLE " + TABLE_AVAILABILITIES + "("
                + COLUMN_AVAILABILITY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_DOCTOR_ID_FK + " INTEGER,"
                + COLUMN_AVAILABILITY_DATE + " TEXT,"
                + COLUMN_START_TIME + " TEXT,"
                + COLUMN_END_TIME + " TEXT,"
                + COLUMN_IS_BOOKED + " INTEGER DEFAULT 0," // 0 (false) ou 1 (true)
                + "FOREIGN KEY(" + COLUMN_DOCTOR_ID_FK + ") REFERENCES " + TABLE_DOCTORS + "(" + COLUMN_DOCTOR_ID + ")"
                + ")";
        db.execSQL(CREATE_AVAILABILITIES_TABLE);

        String CREATE_APPOINTMENTS_TABLE = "CREATE TABLE " + TABLE_APPOINTMENTS + "("
                + COLUMN_APPOINTMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PATIENT_ID + " INTEGER,"
                + COLUMN_DOCTOR_ID_FK + " INTEGER,"
                + COLUMN_SERVICE + " TEXT,"
                + COLUMN_DATE + " TEXT,"
                + COLUMN_TIME + " TEXT,"
                + COLUMN_NOTES + " TEXT,"
                + COLUMN_STATUS + " TEXT," // 'pending', 'confirmed', 'completed', 'canceled'
                + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "FOREIGN KEY(" + COLUMN_PATIENT_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "),"
                + "FOREIGN KEY(" + COLUMN_DOCTOR_ID_FK + ") REFERENCES " + TABLE_DOCTORS + "(" + COLUMN_DOCTOR_ID + ")"
                + ")";
        db.execSQL(CREATE_APPOINTMENTS_TABLE);

        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_NAME, "SuperAdmin");
        adminValues.put(COLUMN_EMAIL, "admin@psychiatre.com");
        adminValues.put(COLUMN_PASSWORD, "admin123");
        adminValues.put(COLUMN_USER_TYPE, "admin");
        db.insert(TABLE_USERS, null, adminValues);
        Log.i(TAG, "Compte administrateur par défaut créé.");
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Suppression des tables existantes pour une recréation (détruit les données existantes)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_AVAILABILITIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // =========================================================================
    // CRUD : USERS (Utilisateurs)
    // =========================================================================

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?";
            cursor = db.rawQuery(query, new String[]{email});
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_USER_TYPE, "patient");
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean addAdmin(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_USER_TYPE, "admin");
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkAdmin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS +
                    " WHERE " + COLUMN_EMAIL + " = ? AND " +
                    COLUMN_PASSWORD + " = ? AND " +
                    COLUMN_USER_TYPE + " = 'admin'";
            cursor = db.rawQuery(query, new String[]{email, password});
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
        user.setUserType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_TYPE)));

        int passwordIndex = cursor.getColumnIndex(COLUMN_PASSWORD);
        if (passwordIndex != -1) {
            user.setPassword(cursor.getString(passwordIndex));
        }

        int ageIndex = cursor.getColumnIndex(COLUMN_AGE);
        if (ageIndex != -1) {
            user.setAge(cursor.getInt(ageIndex));
        }

        int healthStatusIndex = cursor.getColumnIndex(COLUMN_HEALTH_STATUS);
        if (healthStatusIndex != -1) {
            user.setHealthStatus(cursor.getString(healthStatusIndex));
        }
        return user;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + " = ?", new String[]{email}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        }
        return user;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        }
        return user;
    }

    public boolean updateUser(int userId, String name, String email, int age, String healthStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_HEALTH_STATUS, healthStatus);
        int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        return result > 0;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        return result > 0;
    }

    // =========================================================================
    // CRUD : DOCTORS (Docteurs)
    // =========================================================================

    public boolean addDoctor(String name, String specialty, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DOCTOR_NAME, name);
        values.put(COLUMN_SPECIALTY, specialty);
        values.put(COLUMN_PHONE, phone);
        long result = db.insert(TABLE_DOCTORS, null, values);
        return result != -1;
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_DOCTORS, null, null, null, null, null, COLUMN_DOCTOR_NAME + " ASC")) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Doctor doctor = new Doctor();
                    doctor.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_ID)));
                    doctor.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_NAME)));
                    doctor.setSpecialty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SPECIALTY)));
                    doctor.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
                    doctors.add(doctor);
                } while (cursor.moveToNext());
            }
        }
        return doctors;
    }

    public Doctor getDoctorById(int doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Doctor doctor = null;
        try (Cursor cursor = db.query(TABLE_DOCTORS, null, COLUMN_DOCTOR_ID + " = ?", new String[]{String.valueOf(doctorId)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                doctor = new Doctor();
                doctor.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_ID)));
                doctor.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_NAME)));
                doctor.setSpecialty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SPECIALTY)));
                doctor.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
            }
        }
        return doctor;
    }

    public boolean deleteDoctor(int doctorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_APPOINTMENTS, COLUMN_DOCTOR_ID_FK + " = ?", new String[]{String.valueOf(doctorId)});
        db.delete(TABLE_AVAILABILITIES, COLUMN_DOCTOR_ID_FK + " = ?", new String[]{String.valueOf(doctorId)});
        int result = db.delete(TABLE_DOCTORS, COLUMN_DOCTOR_ID + " = ?", new String[]{String.valueOf(doctorId)});
        return result > 0;
    }

    // =========================================================================
    // CRUD : APPOINTMENTS (Rendez-vous)
    // =========================================================================

    public boolean addAppointment(int patientId, int doctorId, String service, String date, String time, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PATIENT_ID, patientId);
        values.put(COLUMN_DOCTOR_ID_FK, doctorId);
        values.put(COLUMN_SERVICE, service);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TIME, time);
        values.put(COLUMN_NOTES, notes);
        values.put(COLUMN_STATUS, "pending");
        long result = db.insert(TABLE_APPOINTMENTS, null, values);
        return result != -1;
    }

    private Appointment cursorToAppointment(Cursor cursor) {
        Appointment appointment = new Appointment();
        appointment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APPOINTMENT_ID)));
        appointment.setPatientId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PATIENT_ID)));
        appointment.setDoctorId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_ID_FK)));
        appointment.setService(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERVICE)));
        appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
        appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME)));

        int notesIndex = cursor.getColumnIndex(COLUMN_NOTES);
        if (notesIndex != -1) {
            appointment.setNotes(cursor.getString(notesIndex));
        }
        int statusIndex = cursor.getColumnIndex(COLUMN_STATUS);
        if (statusIndex != -1) {
            appointment.setStatus(cursor.getString(statusIndex));
        }
        int createdAtIndex = cursor.getColumnIndex(COLUMN_CREATED_AT);
        if (createdAtIndex != -1) {
            appointment.setCreatedAt(cursor.getString(createdAtIndex));
        }

        int patientNameIndex = cursor.getColumnIndex("patient_name");
        if (patientNameIndex != -1) {
            appointment.setPatientName(cursor.getString(patientNameIndex));
        }

        int doctorNameIndex = cursor.getColumnIndex("doctor_name");
        if (doctorNameIndex != -1) {
            appointment.setDoctorName(cursor.getString(doctorNameIndex));
        }
        return appointment;
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT a.*, p." + COLUMN_NAME + " as patient_name, d." + COLUMN_DOCTOR_NAME + " as doctor_name " +
                "FROM " + TABLE_APPOINTMENTS + " a " +
                "JOIN " + TABLE_USERS + " p ON a." + COLUMN_PATIENT_ID + " = p." + COLUMN_USER_ID + " " +
                "JOIN " + TABLE_DOCTORS + " d ON a." + COLUMN_DOCTOR_ID_FK + " = d." + COLUMN_DOCTOR_ID +
                " ORDER BY a." + COLUMN_DATE + " DESC, a." + COLUMN_TIME + " DESC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    appointments.add(cursorToAppointment(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while getting all appointments: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return appointments;
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT a.*, d." + COLUMN_DOCTOR_NAME + " as doctor_name " +
                "FROM " + TABLE_APPOINTMENTS + " a " +
                "LEFT JOIN " + TABLE_DOCTORS + " d ON a." + COLUMN_DOCTOR_ID_FK + " = d." + COLUMN_DOCTOR_ID + " " +
                "WHERE a." + COLUMN_PATIENT_ID + " = ? ORDER BY a." + COLUMN_DATE + " DESC, a." + COLUMN_TIME + " DESC";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(patientId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    appointments.add(cursorToAppointment(cursor));
                } while (cursor.moveToNext());
            }
        }
        return appointments;
    }

    public Appointment getNextActiveAppointmentForPatient(int patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Appointment appointment = null;

        String currentDateTime = getCurrentDateTimeString().replace(" ", "");

        String query = "SELECT a.*, d." + COLUMN_DOCTOR_NAME + " as doctor_name " +
                "FROM " + TABLE_APPOINTMENTS + " a " +
                "LEFT JOIN " + TABLE_DOCTORS + " d ON a." + COLUMN_DOCTOR_ID_FK + " = d." + COLUMN_DOCTOR_ID + " " +
                "WHERE a." + COLUMN_PATIENT_ID + " = ? " +
                "AND (a." + COLUMN_DATE + " || a." + COLUMN_TIME + ") >= ? " +
                "AND a." + COLUMN_STATUS + " IN ('pending', 'confirmed') " +
                "ORDER BY (a." + COLUMN_DATE + " || a." + COLUMN_TIME + ") ASC LIMIT 1";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(patientId), currentDateTime})) {
            if (cursor != null && cursor.moveToFirst()) {
                appointment = cursorToAppointment(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération du prochain RV: " + e.getMessage());
        }
        return appointment;
    }

    // =========================================================================
    // CRUD : AVAILABILITIES (Disponibilités)
    // =========================================================================

    public boolean addAvailability(int doctorId, String date, String startTime, String endTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DOCTOR_ID_FK, doctorId);
        values.put(COLUMN_AVAILABILITY_DATE, date);
        values.put(COLUMN_START_TIME, startTime);
        values.put(COLUMN_END_TIME, endTime);
        values.put(COLUMN_IS_BOOKED, 0);
        long result = db.insert(TABLE_AVAILABILITIES, null, values);
        return result != -1;
    }

    public List<Availability> getAvailableSlots(int doctorId, String date) {
        List<Availability> availabilities = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_AVAILABILITIES +
                " WHERE " + COLUMN_DOCTOR_ID_FK + " = ? AND " +
                COLUMN_AVAILABILITY_DATE + " = ? AND " +
                COLUMN_IS_BOOKED + " = 0 " +
                "ORDER BY " + COLUMN_START_TIME + " ASC";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(doctorId), date})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Availability availability = new Availability();
                    availability.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AVAILABILITY_ID)));
                    availability.setDoctorId(doctorId);
                    availability.setDate(date);
                    availability.setStartTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_TIME)));
                    availability.setEndTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_TIME)));
                    availability.setBooked(false);

                    availabilities.add(availability);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération des créneaux disponibles: " + e.getMessage());
        }
        return availabilities;
    }

    public boolean markAvailabilityAsBooked(int availabilityId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_BOOKED, 1);

        int result = db.update(
                TABLE_AVAILABILITIES,
                values,
                COLUMN_AVAILABILITY_ID + " = ?",
                new String[]{String.valueOf(availabilityId)}
        );
        return result > 0;
    }

    public List<Availability> getAllAvailabilities() {

        List<Availability> availabilities = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "a." + COLUMN_AVAILABILITY_ID + ", " +
                        "a." + COLUMN_DOCTOR_ID_FK + ", " +
                        "a." + COLUMN_AVAILABILITY_DATE + ", " +
                        "a." + COLUMN_START_TIME + ", " +
                        "a." + COLUMN_END_TIME + ", " +
                        "a." + COLUMN_IS_BOOKED + " AS is_booked, " +
                        "d." + COLUMN_DOCTOR_NAME + " AS doctor_name " +
                        "FROM " + TABLE_AVAILABILITIES + " a " +
                        "JOIN " + TABLE_DOCTORS + " d " +
                        "ON a." + COLUMN_DOCTOR_ID_FK + " = d." + COLUMN_DOCTOR_ID + " " +
                        "ORDER BY a." + COLUMN_AVAILABILITY_DATE + " ASC, a." + COLUMN_START_TIME + " ASC";

        try (Cursor cursor = db.rawQuery(query, null)) {

            if (cursor.moveToFirst()) {
                do {
                    Availability availability = new Availability();

                    availability.setId(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AVAILABILITY_ID))
                    );
                    availability.setDoctorId(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOCTOR_ID_FK))
                    );
                    availability.setDate(
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AVAILABILITY_DATE))
                    );
                    availability.setStartTime(
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_TIME))
                    );
                    availability.setEndTime(
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_TIME))
                    );

                    // ✅ LECTURE CORRECTE (0 = disponible, 1 = réservé)
                    availability.setBooked(
                            cursor.getInt(cursor.getColumnIndexOrThrow("is_booked")) == 1
                    );

                    availability.setDoctorName(
                            cursor.getString(cursor.getColumnIndexOrThrow("doctor_name"))
                    );

                    availabilities.add(availability);

                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error while getting all availabilities", e);
        }

        return availabilities;
    }


    // =========================================================================
    // REQUÊTES SPÉCIFIQUES ADMINISTRATEUR
    // =========================================================================

    public List<PatientWithAppointment> getAllPatientsWithNextAppointment() {
        List<PatientWithAppointment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String PATIENT_QUERY = "SELECT " + COLUMN_USER_ID + ", " + COLUMN_NAME + ", " + COLUMN_EMAIL +
                " FROM " + TABLE_USERS +
                " WHERE " + COLUMN_USER_TYPE + " = 'patient' " +
                "ORDER BY " + COLUMN_NAME + " ASC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(PATIENT_QUERY, null);

            if (cursor.moveToFirst()) {
                do {
                    int patientId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
                    String patientName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                    String patientEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));

                    User patientUser = new User();
                    patientUser.setId(patientId);
                    patientUser.setName(patientName);
                    patientUser.setEmail(patientEmail);
                    patientUser.setUserType("patient");

                    PatientWithAppointment pwa = new PatientWithAppointment(patientUser);

                    Appointment nextAppointment = getNextActiveAppointmentForPatient(patientId);

                    if (nextAppointment != null) {
                        pwa.setNextAppointment(nextAppointment);

                        Doctor doctor = getDoctorById(nextAppointment.getDoctorId());
                        pwa.setDoctor(doctor);
                    }

                    list.add(pwa);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de getAllPatientsWithNextAppointment: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    // =========================================================================
    // MÉTHODES DE STATISTIQUES
    // =========================================================================

    public int getTotalPatients() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            String query = "SELECT COUNT(" + COLUMN_USER_ID + ") FROM " + TABLE_USERS +
                    " WHERE " + COLUMN_USER_TYPE + " = 'patient'";
            cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de getTotalPatients: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return count;
    }

    public int getTotalAppointments() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            String query = "SELECT COUNT(" + COLUMN_APPOINTMENT_ID + ") FROM " + TABLE_APPOINTMENTS;
            cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de getTotalAppointments: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return count;
    }

    public int getAppointmentCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            String query = "SELECT COUNT(" + COLUMN_APPOINTMENT_ID + ") FROM " + TABLE_APPOINTMENTS + " WHERE " + COLUMN_STATUS + " = ?";
            cursor = db.rawQuery(query, new String[]{status});
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while getting appointment count by status: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return count;
    }

    // =========================================================================
    // UTILITAIRES
    // =========================================================================

    private String getCurrentDateTimeString() {
        // Le format est YYYY-MM-DD HH:MM (utilisé pour la comparaison lexicographique dans SQL)
        SimpleDateFormat sdf = new SimpleDateFormat(DB_DATETIME_FORMAT, Locale.getDefault());
        return sdf.format(new Date()).replace(":", ""); // Supprimer les deux points pour la comparaison SQL
    }

}