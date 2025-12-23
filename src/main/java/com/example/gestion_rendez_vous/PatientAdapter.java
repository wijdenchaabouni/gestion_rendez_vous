package com.example.gestion_rendez_vous;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<PatientWithAppointment> patientList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(PatientWithAppointment patient);
    }

    public PatientAdapter(List<PatientWithAppointment> patientList, OnItemClickListener listener) {
        this.patientList = patientList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        PatientWithAppointment patient = patientList.get(position);
        holder.bind(patient, listener);
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    public void updateList(List<PatientWithAppointment> newList) {
        this.patientList = newList;
        notifyDataSetChanged();
    }

    public static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView patientName, appointmentDoctor, appointmentDateTime;
        LinearLayout appointmentDetailsContainer;
        TextView noAppointmentView;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            patientName = itemView.findViewById(R.id.patient_name);
            appointmentDetailsContainer = itemView.findViewById(R.id.appointment_details_container);
            appointmentDoctor = itemView.findViewById(R.id.appointment_doctor);
            appointmentDateTime = itemView.findViewById(R.id.appointment_date_time);
            noAppointmentView = itemView.findViewById(R.id.no_appointment_view);
        }

        public void bind(final PatientWithAppointment patient, final OnItemClickListener listener) {
            patientName.setText(patient.getPatientName());

            Appointment nextAppointment = patient.getNextAppointment();

            if (nextAppointment != null) {
                appointmentDetailsContainer.setVisibility(View.VISIBLE);
                noAppointmentView.setVisibility(View.GONE);

                String dateTime = nextAppointment.getDate() + " à " + nextAppointment.getTime();
                String doctorName = nextAppointment.getDoctorName();
                String doctorInfo = "Dr. " + (doctorName != null ? doctorName : "N/A");

                appointmentDoctor.setText(doctorInfo);
                appointmentDateTime.setText(dateTime);
            } else {
                appointmentDetailsContainer.setVisibility(View.GONE);
                noAppointmentView.setVisibility(View.VISIBLE);
            }

            itemView.setOnClickListener(v -> listener.onItemClick(patient));
        }
    }
}
