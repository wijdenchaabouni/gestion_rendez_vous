package com.example.gestion_rendez_vous;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ManageAvailabilitiesActivity extends AppCompatActivity {

    private Spinner doctorSpinner;
    private EditText editDate, editStartTime, editEndTime;
    private Button btnAddAvailability;

    private DatabaseHelper dbHelper;
    private List<Doctor> doctorList;
    private Doctor selectedDoctor;

    private SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_availabilities); // Créez ce fichier XML

        dbHelper = new DatabaseHelper(this);

        doctorSpinner = findViewById(R.id.spinner_doctor);
        editDate = findViewById(R.id.edit_availability_date);
        editStartTime = findViewById(R.id.edit_start_time);
        editEndTime = findViewById(R.id.edit_end_time);
        btnAddAvailability = findViewById(R.id.btn_add_availability);

        loadDoctorSpinner();
        setupDateAndTimePickers();

        btnAddAvailability.setOnClickListener(v -> addAvailability());
    }

    private void loadDoctorSpinner() {
        doctorList = dbHelper.getAllDoctors();

        if (doctorList.isEmpty()) {
            Toast.makeText(this, "Veuillez ajouter des médecins d'abord.", Toast.LENGTH_LONG).show();
            return;
        }

        ArrayAdapter<Doctor> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                doctorList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        doctorSpinner.setAdapter(adapter);

        doctorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDoctor = doctorList.get(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedDoctor = null;
            }
        });
        //selectedDoctor = doctorList.get(0); // Sélectionner le premier par défaut
    }

    private void setupDateAndTimePickers() {
        Calendar calendar = Calendar.getInstance();

        // Sélecteur de Date
        editDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        editDate.setText(dbDateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        // Sélecteur d'Heure de début
        editStartTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        editStartTime.setText(timeFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePickerDialog.show();
        });

        // Sélecteur d'Heure de fin
        editEndTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        editEndTime.setText(timeFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePickerDialog.show();
        });
    }

    private void addAvailability() {
        if (selectedDoctor == null) {
            Toast.makeText(this, "Sélectionnez un médecin.", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = editDate.getText().toString();
        String startTime = editStartTime.getText().toString();
        String endTime = editEndTime.getText().toString();

        if (TextUtils.isEmpty(date) || TextUtils.isEmpty(startTime) || TextUtils.isEmpty(endTime)) {
            Toast.makeText(this, "Veuillez remplir tous les champs de date/heure.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation simple de l'heure de fin > heure de début (vous pouvez la rendre plus robuste)
        if (startTime.compareTo(endTime) >= 0) {
            Toast.makeText(this, "L'heure de fin doit être après l'heure de début.", Toast.LENGTH_LONG).show();
            return;
        }

        boolean success = dbHelper.addAvailability(
                selectedDoctor.getId(),
                date,
                startTime,
                endTime
        );

        if (success) {
            Toast.makeText(this, "Créneau ajouté pour Dr. " + selectedDoctor.getName() + ".", Toast.LENGTH_LONG).show();
            // Réinitialiser les champs de temps pour le prochain ajout
            editStartTime.setText("");
            editEndTime.setText("");
        } else {
            Toast.makeText(this, "Erreur lors de l'ajout. Le créneau existe peut-être déjà.", Toast.LENGTH_LONG).show();
        }
    }
}