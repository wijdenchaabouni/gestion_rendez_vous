package com.example.gestion_rendez_vous;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private List<Appointment> appointmentList;

    public AppointmentAdapter(List<Appointment> appointmentList) {
        this.appointmentList = appointmentList;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        holder.bind(appointment);
    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    public static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView textViewPatientName, textViewDateTime, textViewTime, textViewService;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewPatientName = itemView.findViewById(R.id.text_view_patient_name);
            textViewDateTime = itemView.findViewById(R.id.text_view_date_time);
            textViewTime = itemView.findViewById(R.id.text_view_time);
            textViewService = itemView.findViewById(R.id.text_view_service);
        }

        public void bind(Appointment appointment) {
            textViewPatientName.setText(appointment.getDoctorName());
            textViewDateTime.setText(appointment.getDate());
            textViewTime.setText(appointment.getTime());
            textViewService.setText(appointment.getService());
        }
    }
}
