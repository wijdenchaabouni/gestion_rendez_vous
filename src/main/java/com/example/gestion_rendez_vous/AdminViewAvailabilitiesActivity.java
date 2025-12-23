package com.example.gestion_rendez_vous;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminViewAvailabilitiesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private AdminAvailabilityAdapter adapter; // Utilisation du nouvel adaptateur

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_availabilities);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_availabilities);

        // Assurez-vous que l'ID est correct (il correspond à activity_admin_view_availabilities.xml)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadAvailabilities();
    }

    private void loadAvailabilities() {
        List<Availability> availabilityList = dbHelper.getAllAvailabilities();

        if (availabilityList.isEmpty()) {
            Toast.makeText(this, "Aucune disponibilité enregistrée.", Toast.LENGTH_LONG).show();
        }

        // CORRECTION : Initialisation et définition de l'adaptateur
        adapter = new AdminAvailabilityAdapter(this, availabilityList);
        recyclerView.setAdapter(adapter);

        Toast.makeText(this, availabilityList.size() + " créneaux chargés.", Toast.LENGTH_SHORT).show();
    }
}