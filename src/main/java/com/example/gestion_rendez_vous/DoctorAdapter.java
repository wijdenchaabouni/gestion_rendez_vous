package com.example.gestion_rendez_vous;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {
    private List<Doctor> doctorList;
    private Context context;
    private ManageDoctorsActivity activity;
    public DoctorAdapter(Context context, List<Doctor> doctorList) {
        this.context = context;
        this.doctorList = doctorList;
        if (context instanceof ManageDoctorsActivity) {
            this.activity = (ManageDoctorsActivity) context;
        }
    }

    /** Permet de mettre à jour les données et de rafraîchir la liste */
    public void updateList(List<Doctor> newList) {
        this.doctorList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Charge la mise en page de l'élément unique
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        final Doctor doctor = doctorList.get(position);

        holder.tvName.setText(doctor.getName());
        holder.tvSpecialty.setText("Spécialité: " + doctor.getSpecialty());
        holder.tvPhone.setText("Téléphone: " + doctor.getPhone());

        // Affichage de l'ID (utile pour le débogage/Admin)
        holder.tvId.setText("ID: " + doctor.getId());

        holder.btnDelete.setOnClickListener(v -> {
            if (activity != null) {
                // Appelle la méthode de suppression dans l'activité
                activity.deleteDoctor(doctor);
            }
        });
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    /** ViewHolder interne pour l'élément de liste */
    public static class DoctorViewHolder extends RecyclerView.ViewHolder {
        public TextView tvId, tvName, tvSpecialty, tvPhone;
        public Button btnDelete;

        public DoctorViewHolder(View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_doctor_id);
            tvName = itemView.findViewById(R.id.tv_doctor_name_item);
            tvSpecialty = itemView.findViewById(R.id.tv_doctor_specialty_item);
            tvPhone = itemView.findViewById(R.id.tv_doctor_phone_item);
            btnDelete = itemView.findViewById(R.id.btn_delete_doctor);
        }
    }
}