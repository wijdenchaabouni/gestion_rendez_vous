package com.example.gestion_rendez_vous;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class priseActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerService, spinnerDoctor;
    private TextInputEditText editDate, editNotes;
    private MaterialButton buttonConfirm, buttonCancel;
    private GridLayout timeSlotsGrid;
    private String selectedDate = "";
    private String selectedTime = "";
    private Doctor selectedDoctor = null;
    private int selectedAvailabilityId = -1;
    private DatabaseHelper dbHelper;
    private List<Doctor> doctorList;
    private List<Availability> currentAvailabilities = new ArrayList<>();
    private static final int CURRENT_PATIENT_ID = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prise);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();
        setupServiceSpinner();
        loadDoctorSpinner(); // Chargement des médecins
    }
    private void initViews() {
        spinnerService = findViewById(R.id.spinner_service);
        spinnerDoctor = findViewById(R.id.spinner_doctor); // NOUVEAU
        editDate = findViewById(R.id.edit_date);
        editNotes = findViewById(R.id.edit_notes);
        buttonConfirm = findViewById(R.id.button_confirm_appointment);
        buttonCancel = findViewById(R.id.button_cancel);
        timeSlotsGrid = findViewById(R.id.time_slots_grid);

        timeSlotsGrid.removeAllViews();
    }

    private void setupListeners() {
        editDate.setOnClickListener(v -> showDatePicker());
        editDate.setFocusable(false);

        spinnerDoctor.setOnItemClickListener((parent, view, position, id) -> {
            selectedDoctor = doctorList.get(position);
            editDate.setText("");
            selectedDate = "";
            updateTimeSlotsGrid();
        });

        buttonConfirm.setOnClickListener(v -> confirmAppointment());
        buttonCancel.setOnClickListener(v -> finish());
    }

    private void setupServiceSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.service_options, android.R.layout.simple_dropdown_item_1line
        );
        spinnerService.setAdapter(adapter);
    }

    //Chargement des médecins
    private void loadDoctorSpinner() {
        doctorList = dbHelper.getAllDoctors();
        if (doctorList.isEmpty()) {
            Toast.makeText(this, "Aucun docteur disponible pour le moment.", Toast.LENGTH_LONG).show();
            return;
        }

        ArrayAdapter<Doctor> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                doctorList
        );
        spinnerDoctor.setAdapter(adapter);

    }

    private void showDatePicker() {
        if (selectedDoctor == null) {
            Toast.makeText(this, "Veuillez choisir un docteur d'abord.", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    String dbFormatDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                    String displayDate = String.format(Locale.FRENCH, "%02d/%02d/%04d", day, month + 1, year);

                    selectedDate = dbFormatDate;
                    editDate.setText(displayDate);

                    updateTimeSlotsGrid();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePicker.show();
    }

    private void updateTimeSlotsGrid() {
        timeSlotsGrid.removeAllViews();
        selectedAvailabilityId = -1;

        if (selectedDoctor == null || selectedDate.isEmpty()) {
            TextView msg = new TextView(this);
            msg.setText("Sélectionnez un docteur et une date.");
            timeSlotsGrid.addView(msg);
            return;
        }

        currentAvailabilities = dbHelper.getAvailableSlots(selectedDoctor.getId(), selectedDate);

        if (currentAvailabilities.isEmpty()) {
            TextView msg = new TextView(this);
            msg.setText("Aucun créneau disponible pour cette date.");
            timeSlotsGrid.addView(msg);
            return;
        }

        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        int slotIndex = 0;
        for (Availability avail : currentAvailabilities) {


            MaterialCardView cardView = (MaterialCardView) inflater.inflate(R.layout.time_slot_template, timeSlotsGrid, false);
            TextView timeText = cardView.findViewById(R.id.time_text);

            timeText.setText(avail.getStartTime() + " - " + avail.getEndTime());

            final int finalIndex = slotIndex;
            cardView.setOnClickListener(v -> selectTimeSlot(cardView, finalIndex));

            timeSlotsGrid.addView(cardView);
            slotIndex++;
        }
    }
    private void selectTimeSlot(MaterialCardView selectedCard, int index) {
        for (int i = 0; i < timeSlotsGrid.getChildCount(); i++) {
            View view = timeSlotsGrid.getChildAt(i);
            if (view instanceof MaterialCardView) {
                ((MaterialCardView) view).setCardBackgroundColor(Color.WHITE);
                ((MaterialCardView) view).setStrokeWidth(1);
            }
        }

        selectedCard.setCardBackgroundColor(getResources().getColor(R.color.colorPrimaryLight));
        selectedCard.setStrokeWidth(3);

        Availability selectedAvail = currentAvailabilities.get(index);
        selectedAvailabilityId = selectedAvail.getId();
        selectedTime = selectedAvail.getStartTime(); // On stocke l'heure de début pour l'Appointment

        Toast.makeText(this, "Créneau sélectionné: " + selectedTime, Toast.LENGTH_SHORT).show();
    }

    private void confirmAppointment() {

        if (spinnerService.getText().toString().isEmpty()) {
            Toast.makeText(this, "Sélectionnez un service", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedDoctor == null) {
            Toast.makeText(this, "Sélectionnez un docteur", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedAvailabilityId == -1) {
            Toast.makeText(this, "Sélectionnez un créneau horaire", Toast.LENGTH_SHORT).show();
            return;
        }
        String service = spinnerService.getText().toString();
        String notes = editNotes.getText().toString();
        int doctorId = selectedDoctor.getId();
        // Enregistrement du RV
        boolean successAppointment = dbHelper.addAppointment(
                CURRENT_PATIENT_ID,
                doctorId,
                service,
                selectedDate,
                selectedTime,
                notes
        );
        boolean successUpdateAvail = false;
        if (successAppointment) {
            successUpdateAvail = dbHelper.markAvailabilityAsBooked(selectedAvailabilityId);
        }
        if (successAppointment && successUpdateAvail) {
            Toast.makeText(this, "✅ Rendez-vous confirmé avec Dr. " + selectedDoctor.getName() + "!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "❌ Erreur lors de la confirmation ou de la réservation du créneau.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
