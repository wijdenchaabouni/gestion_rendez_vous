package com.example.gestion_rendez_vous;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gestion_rendez_vous.AdminAppointmentsAdapter;


import java.util.List;

public class PatientsFragment extends Fragment implements AdminAppointmentsAdapter.OnAppointmentActionListener {

    private static final String TAG = "PatientsFragment";

    private RecyclerView recyclerView;
    private TextView emptyView;
    private DatabaseHelper dbHelper;
    private AdminAppointmentsAdapter adapter;

    public PatientsFragment() {
        // Constructeur public requis
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Le layout que vous avez fourni
        View view = inflater.inflate(R.layout.fragment_patients, container, false);

        // Assurez-vous d'initialiser le DatabaseHelper avec le contexte
        dbHelper = new DatabaseHelper(getContext());

        // 1. Initialisation des Vues (utilisant les IDs de votre XML)
        recyclerView = view.findViewById(R.id.patients_recycler_view);
        emptyView = view.findViewById(R.id.patients_empty_view);

        // 2. Configuration du RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // 3. Charger les données
        loadPatientsAndAppointments();

        return view;
    }

    // Recharge les données lorsque le fragment est visible
    @Override
    public void onResume() {
        super.onResume();
        loadPatientsAndAppointments();
    }

    /**
     * Charge tous les patients et leurs prochains rendez-vous actifs.
     */
    private void loadPatientsAndAppointments() {
        // NOTE IMPORTANTE: Cette méthode est très sensible au SQL de DatabaseHelper.
        // Elle doit retourner TOUS les patients (même sans RV futur).
        List<PatientWithAppointment> patientList = dbHelper.getAllPatientsWithNextAppointment();

        Log.d(TAG, "Nombre de Patients/RV récupérés : " + patientList.size());

        if (patientList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            if (adapter == null) {
                // Créer l'adaptateur la première fois
                adapter = new AdminAppointmentsAdapter(patientList, this); // 'this' pour l'écouteur d'action
                recyclerView.setAdapter(adapter);
            } else {
                // Mettre à jour la liste sans recréer l'adaptateur
                adapter.updateList(patientList);
            }
        }
    }

    // Gère l'action de clic sur la carte d'un patient/RV
    @Override
    public void onAppointmentClick(PatientWithAppointment pwa) {
        // utilise getNextAppointment(), qui est bien implémenté dans la classe PatientWithAppointment.

        // NOTE: Si le patient n'a pas de RV futur, pwa.getNextAppointment() retourne null.
        // C'est la raison pour laquelle la vérification est cruciale ici.
        String rvInfo = pwa.getNextAppointment() != null ?
                "RV le " + pwa.getNextAppointment().getDate() + " à " + pwa.getNextAppointment().getTime() :
                "Aucun RV futur";

        Toast.makeText(getContext(), "Patient: " + pwa.getPatientName() + ". " + rvInfo, Toast.LENGTH_LONG).show();

        // TODO: Implémentez ici la navigation vers une activité de détail
        // ou une boîte de dialogue pour l'édition/annulation du RV ou les détails du patient.

        /*
        Intent detailIntent = new Intent(getActivity(), PatientDetailActivity.class);
        detailIntent.putExtra("patient_id", pwa.getPatientId());
        startActivity(detailIntent);
        */
    }
}
