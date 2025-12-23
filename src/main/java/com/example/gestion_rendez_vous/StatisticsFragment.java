package com.example.gestion_rendez_vous;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.List;

public class StatisticsFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private TextView textViewTotalPatients, textViewTotalAppointments;
    private TextView textViewPending, textViewConfirmed, textViewCancelled;
    private PieChart pieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        dbHelper = new DatabaseHelper(getContext());


        textViewTotalPatients = view.findViewById(R.id.text_view_total_patients);
        textViewTotalAppointments = view.findViewById(R.id.text_view_total_appointments);
        textViewPending = view.findViewById(R.id.text_view_pending);
        textViewConfirmed = view.findViewById(R.id.text_view_confirmed);
        textViewCancelled = view.findViewById(R.id.text_view_cancelled);
        pieChart = view.findViewById(R.id.pie_chart);


        loadStatistics();

        return view;
    }

    private void loadStatistics() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Récupérer les statistiques
                final int totalPatients = dbHelper.getTotalPatients();
                final int totalAppointments = dbHelper.getTotalAppointments();
                final int pendingCount = dbHelper.getAppointmentCountByStatus("pending");
                final int confirmedCount = dbHelper.getAppointmentCountByStatus("confirmed");
                final int cancelledCount = dbHelper.getAppointmentCountByStatus("cancelled");

                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        textViewTotalPatients.setText(String.valueOf(totalPatients));
                        textViewTotalAppointments.setText(String.valueOf(totalAppointments));
                        textViewPending.setText(String.valueOf(pendingCount));
                        textViewConfirmed.setText(String.valueOf(confirmedCount));
                        textViewCancelled.setText(String.valueOf(cancelledCount));

                        setupPieChart(pendingCount, confirmedCount, cancelledCount);
                    }
                });
            }
        }).start();
    }

    private void setupPieChart(int pending, int confirmed, int cancelled) {
        // Créer les données pour le graphique
        List<PieEntry> entries = new ArrayList<>();

        if (pending > 0) entries.add(new PieEntry(pending, "En attente"));
        if (confirmed > 0) entries.add(new PieEntry(confirmed, "Confirmés"));
        if (cancelled > 0) entries.add(new PieEntry(cancelled, "Annulés"));

        PieDataSet dataSet = new PieDataSet(entries, "Statut des rendez-vous");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);

        // Configurer le graphique
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Répartition");
        pieChart.setCenterTextSize(14f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(30f);
        pieChart.animateY(1000);
        pieChart.invalidate(); // Rafraîchir
    }

    @Override
    public void onResume() {
        super.onResume();

        loadStatistics();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}