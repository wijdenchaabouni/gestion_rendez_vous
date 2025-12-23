package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    private com.google.android.material.button.MaterialButton btnManageDoctors;
    private com.google.android.material.button.MaterialButton btnManageAvailabilities;
    private com.google.android.material.button.MaterialButton btnViewDataTabs;
    private com.google.android.material.button.MaterialButton btnViewAllAvailabilities;
    private com.google.android.material.button.MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialisation des vues (Vérifiez les IDs dans activity_admin_dashboard.xml)
        btnManageDoctors = findViewById(R.id.btn_manage_doctors);
        btnManageAvailabilities = findViewById(R.id.btn_manage_availabilities);
        btnViewDataTabs = findViewById(R.id.btn_view_data_tabs);
        btnViewAllAvailabilities = findViewById(R.id.btn_view_all_availabilities);
        btnLogout = findViewById(R.id.btn_admin_logout);

        // Vérification minimale avant d'attacher les listeners
        if (btnManageDoctors != null) {
            setupListeners();
        } else {
            // Afficher un message d'erreur si les IDs ne sont pas trouvés, pour le débogage.
            android.util.Log.e("AdminDashboard", "Erreur: Un ID de bouton n'a pas été trouvé.");
        }
    }

    private void setupListeners() {

        // 1. Gérer les Docteurs
        btnManageDoctors.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageDoctorsActivity.class);
            startActivity(intent);
        });

        // 2. Ajouter/Gérer les Disponibilités (Un créneau à la fois)
        btnManageAvailabilities.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageAvailabilitiesActivity.class);
            startActivity(intent);
        });

        // 3. CORRECTION: Voir TOUTES les disponibilités (Liste complète)
        btnViewAllAvailabilities.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminViewAvailabilitiesActivity.class);
            startActivity(intent);
        });

        // 4. Voir les Données (Rendez-vous, Patients, Stats) via onglets
        btnViewDataTabs.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminViewDataActivity.class);
            startActivity(intent);
        });

        // 5. Déconnexion
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}