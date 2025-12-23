package com.example.gestion_rendez_vous;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ManageDoctorsActivity extends AppCompatActivity {

    private EditText editName, editSpecialty, editPhone;
    private Button btnAddDoctor;
    private RecyclerView recyclerView;
    private DoctorAdapter doctorAdapter; // Vous devrez créer cet Adapter
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_doctors); // Créez ce fichier XML

        dbHelper = new DatabaseHelper(this);

        editName = findViewById(R.id.edit_doctor_name);
        editSpecialty = findViewById(R.id.edit_doctor_specialty);
        editPhone = findViewById(R.id.edit_doctor_phone);
        btnAddDoctor = findViewById(R.id.btn_add_doctor);
        recyclerView = findViewById(R.id.recycler_view_doctors);

        setupRecyclerView();

        btnAddDoctor.setOnClickListener(v -> addDoctor());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDoctors(); // Recharger la liste quand on revient sur l'activité
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // L'adapter sera initialisé dans loadDoctors
    }

    private void loadDoctors() {
        List<Doctor> doctors = dbHelper.getAllDoctors();
        if (doctorAdapter == null) {
            doctorAdapter = new DoctorAdapter(this, doctors);
            recyclerView.setAdapter(doctorAdapter);
        } else {
            doctorAdapter.updateList(doctors);
        }
    }

    private void addDoctor() {
        String name = editName.getText().toString().trim();
        String specialty = editSpecialty.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(specialty)) {
            Toast.makeText(this, "Nom et spécialité sont requis.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.addDoctor(name, specialty, phone);

        if (success) {
            Toast.makeText(this, "Dr. " + name + " ajouté avec succès.", Toast.LENGTH_SHORT).show();
            editName.setText("");
            editSpecialty.setText("");
            editPhone.setText("");
            loadDoctors();
        } else {
            Toast.makeText(this, "Erreur lors de l'ajout du docteur.", Toast.LENGTH_SHORT).show();
        }
    }

    // Cette méthode sera appelée depuis l'Adapter pour supprimer
    public void deleteDoctor(Doctor doctor) {
        if (dbHelper.deleteDoctor(doctor.getId())) {
            Toast.makeText(this, doctor.getName() + " supprimé (et ses RV/disponibilités).", Toast.LENGTH_SHORT).show();
            loadDoctors();
        } else {
            Toast.makeText(this, "Échec de la suppression.", Toast.LENGTH_SHORT).show();
        }
    }
}