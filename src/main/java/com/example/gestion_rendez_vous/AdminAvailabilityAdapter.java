package com.example.gestion_rendez_vous;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminAvailabilityAdapter extends RecyclerView.Adapter<AdminAvailabilityAdapter.ViewHolder> {

    private final Context context;
    private final List<Availability> availabilityList;

    // CONSTRUCTEUR
    public AdminAvailabilityAdapter(Context context, List<Availability> availabilityList) {
        this.context = context;
        this.availabilityList = availabilityList;
    }

    // 1. Crée le ViewHolder
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_availability_admin, parent, false);
        return new ViewHolder(view);
    }

    // 2. Lie les données
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Availability availability = availabilityList.get(position);

        // Récupérer le nom du docteur. Assurez-vous que getDoctorName() est disponible dans la classe Availability.
        holder.doctorName.setText(availability.getDoctorName() != null ? availability.getDoctorName() : "Nom Inconnu");

        holder.date.setText(availability.getDate());
        holder.timeSlot.setText(availability.getStartTime() + " - " + availability.getEndTime());

        // Gérer l'affichage du statut (Libre ou Réservé)
        if (availability.isBooked()) {
            holder.status.setText("RÉSERVÉ");
            holder.status.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_red_light));
            holder.status.setTextColor(Color.WHITE);
        } else {
            holder.status.setText("LIBRE");
            holder.status.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_green_light));
            holder.status.setTextColor(Color.BLACK);
        }
    }

    // 3. Retourne le nombre total d'éléments
    @Override
    public int getItemCount() {
        return availabilityList.size();
    }

    // CLASSE INTERNE: DÉFINITION DES VUES
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView doctorName;
        final TextView status;
        final TextView date;
        final TextView timeSlot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            doctorName = itemView.findViewById(R.id.text_doctor_name_admin);
            status = itemView.findViewById(R.id.text_availability_status);
            date = itemView.findViewById(R.id.text_availability_date);
            timeSlot = itemView.findViewById(R.id.text_availability_time_slot);
        }
    }
}