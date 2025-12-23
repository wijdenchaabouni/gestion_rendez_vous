package com.example.gestion_rendez_vous;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gestion_rendez_vous.R;
import com.example.gestion_rendez_vous.PatientWithAppointment;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

public class AdminAppointmentsAdapter extends RecyclerView.Adapter<AdminAppointmentsAdapter.AppointmentAdminViewHolder> {

    private final List<PatientWithAppointment> patientAppointmentList;
    private final OnAppointmentActionListener listener;

    // Interface pour gérer les actions (clic pour voir les détails/confirmer)
    public interface OnAppointmentActionListener {
        void onAppointmentClick(PatientWithAppointment pwa);
    }

    public AdminAppointmentsAdapter(List<PatientWithAppointment> patientAppointmentList, OnAppointmentActionListener listener) {
        this.patientAppointmentList = patientAppointmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentAdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_item_appointment, parent, false);
        return new AppointmentAdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentAdminViewHolder holder, int position) {
        PatientWithAppointment pwa = patientAppointmentList.get(position);
        Context context = holder.itemView.getContext();

        if (pwa.getNextAppointment() != null) {

            holder.patientNameTextView.setText(pwa.getPatientName());

            String dateDisplay = formatDisplayDate(pwa.getNextAppointment().getDate());
            holder.dateTimeTextView.setText(dateDisplay);

            String timeRange = String.format(Locale.getDefault(), "%s - %s",
                    pwa.getNextAppointment().getTime(),
                    calculateEndTime(pwa.getNextAppointment().getTime()));
            holder.timeTextView.setText(timeRange);

            holder.serviceTextView.setText(String.format("• %s •", pwa.getNextAppointment().getService()));

            // Informations additionnelles (Docteur)
            String notesText = pwa.getDoctor() != null ?
                    "Dr. " + pwa.getDoctor().getName() :
                    "Non assigné";
            holder.notesTextView.setText(notesText);
            holder.notesTextView.setVisibility(View.VISIBLE);

            // Statut
            String status = pwa.getNextAppointment().getStatus();
            holder.statusTextView.setText(status.toUpperCase(Locale.ROOT));
            // Mettre à jour la couleur du badge
            applyStatusStyle(context, holder.statusTextView, status);

            // Gestion du clic (clic sur la carte entière)
            holder.itemView.setOnClickListener(v -> listener.onAppointmentClick(pwa));

        } else {
            // Si aucun RV futur n'est trouvé pour ce patient

            // Affiche le nom du patient et indique qu'il n'y a pas de RV
            holder.patientNameTextView.setText(pwa.getPatientName());

            holder.statusTextView.setText("AUCUN RV");
            applyStatusStyle(context, holder.statusTextView, "none");
            holder.dateTimeTextView.setText("Aucun rendez-vous futur");
            holder.timeTextView.setText("");
            holder.serviceTextView.setText("");
            holder.notesTextView.setVisibility(View.GONE);

            // Le clic reste actif pour voir les détails du patient s'il le faut
            holder.itemView.setOnClickListener(v -> listener.onAppointmentClick(pwa));
        }
    }

    @Override
    public int getItemCount() {
        return patientAppointmentList.size();
    }

    // =========================================================================
    // Méthodes utilitaires
    // =========================================================================

    /**
     * Mettre à jour la couleur du fond du statut (assurez-vous d'avoir bg_rounded_status.xml)
     */
    private void applyStatusStyle(Context context, TextView textView, String status) {
        int colorRes;

        String normalizedStatus = status.toLowerCase(Locale.ROOT);

        if (normalizedStatus.equals("pending") || normalizedStatus.equals("en attente")) {

            colorRes = R.color.status_pending;
        } else if (normalizedStatus.equals("confirmed") || normalizedStatus.equals("confirmé")) {

            colorRes = R.color.status_confirmed;
        } else if (normalizedStatus.equals("canceled") || normalizedStatus.equals("annulé")) {

            colorRes = R.color.status_canceled;
        } else {

            colorRes = R.color.status_default;
        }

        // Récupérer le drawable et changer sa couleur

        GradientDrawable background = (GradientDrawable) textView.getBackground().mutate();
        background.setColor(ContextCompat.getColor(context, colorRes));
    }

    /**
     * Simule la fin du RV (en supposant 1 heure de consultation, à ajuster)
     */
    private String calculateEndTime(String startTime) {

        try {
            String[] parts = startTime.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            int endHour = (hour + 1) % 24;
            return String.format(Locale.getDefault(), "%02d:%02d", endHour, minute);
        } catch (Exception e) {
            return "N/A";
        }
    }

    /**
     * Formatte la date 'YYYY-MM-DD' en une chaîne lisible
     */
    private String formatDisplayDate(String dateDb) {
        try {

            // YYYY-MM-DD devient DD/MM/YYYY
            String[] parts = dateDb.split("-");
            if (parts.length == 3) {
                return String.format(Locale.FRENCH, "%s/%s/%s", parts[2], parts[1], parts[0]);
            }
            return dateDb;
        } catch (Exception e) {
            return dateDb;
        }
    }

    public void updateList(List<PatientWithAppointment> newAppointments) {
        patientAppointmentList.clear();
        patientAppointmentList.addAll(newAppointments);
        notifyDataSetChanged();
    }


    // Vue Holder
    public static class AppointmentAdminViewHolder extends RecyclerView.ViewHolder {
        final TextView patientNameTextView;
        final TextView statusTextView;
        final TextView dateTimeTextView;
        final TextView timeTextView;
        final TextView serviceTextView;
        final TextView notesTextView;

        public AppointmentAdminViewHolder(@NonNull View itemView) {
            super(itemView);
            // Liaison des vues basées sur vos IDs XML
            patientNameTextView = itemView.findViewById(R.id.text_view_patient_name);
            statusTextView = itemView.findViewById(R.id.text_view_status);
            dateTimeTextView = itemView.findViewById(R.id.text_view_date_time);
            timeTextView = itemView.findViewById(R.id.text_view_time);
            serviceTextView = itemView.findViewById(R.id.text_view_service);
            notesTextView = itemView.findViewById(R.id.text_view_notes);

        }
    }
}