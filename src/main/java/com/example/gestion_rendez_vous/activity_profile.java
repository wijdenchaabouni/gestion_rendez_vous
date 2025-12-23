package com.example.gestion_rendez_vous;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class activity_profile extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button buttonBack;
    private DatabaseHelper dbHelper;
    private AppointmentAdapter adapter;

    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "userId";
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recycler_view_my_appointments);
        buttonBack = findViewById(R.id.button_back);

        // Récupération de l'utilisateur connecté
        currentUserId = getCurrentUserId();
        if (currentUserId == -1) {
            Toast.makeText(this, "Erreur : utilisateur non connecté", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadAppointments();

        buttonBack.setOnClickListener(v -> finish());
    }

    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }

    private void loadAppointments() {
        List<Appointment> appointments = dbHelper.getAppointmentsByPatient(currentUserId);

        if (appointments.isEmpty()) {
            Toast.makeText(this, "Vous n'avez aucun rendez-vous.", Toast.LENGTH_SHORT).show();
        }

        adapter = new AppointmentAdapter(appointments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
