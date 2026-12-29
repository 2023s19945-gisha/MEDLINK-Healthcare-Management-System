package com.example.medlink;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;
// This file takes the appointment objects and displays them in the ListView
public class AppointmentAdapter extends BaseAdapter {
    // So the same adapter can display appointments differently for patients and doctors
    public enum Mode { PATIENT, DOCTOR }

    public interface AppointmentActionListener {
        void onPrimaryAction(Appointment appointment);// approve
        void onSecondaryAction(Appointment appointment);// reject
        void onAppointmentClick(Appointment appointment);// click hole appointment show update page
    }

    private final LayoutInflater inflater;// Used to convert an XML layout into an actual Android View
    private final List<Appointment> appointments;// contains your appointment data
    private final Mode mode;
    private final AppointmentActionListener listener;// Stores the object that will handle clicks
// constructor
    public AppointmentAdapter(Context context, List<Appointment> appointments, Mode mode,
                              AppointmentActionListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.appointments = appointments;
        this.mode = mode;
        this.listener = listener;
    }
// getCount() appointments.size() = 5
    @Override public int getCount() { return appointments.size(); }
    // getItem()-This gets a particular appointment
    @Override public Appointment getItem(int position) { return appointments.get(position); }
    @Override public long getItemId(int position) { return position; }
//method: getView() - method creates the visual appointment item
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        //Choosing the XML layout
        int layout = mode == Mode.PATIENT ? R.layout.item_patient_appointment
                : R.layout.item_doctor_appointment;
        View view = convertView == null ? inflater.inflate(layout, parent, false) : convertView;
        //positions is =2 third appointment
        Appointment appointment = getItem(position);

        ((TextView) view.findViewById(R.id.tvAppointmentPersonName)).setText(mode == Mode.PATIENT
                ? "Dr. " + safe(appointment.getDoctorName(), "Unknown")
                : safe(appointment.getPatientName(), "Unknown patient"));
     // displaying date and time
        ((TextView) view.findViewById(R.id.tvAppointmentDetails)).setText(
                safe(appointment.getDate(), "Date not available") + " • "
                        + safe(appointment.getTime(), "Time not available"));
// Displaying the reason
        ((TextView) view.findViewById(R.id.tvAppointmentReason)).setText(
                "Reason: " + safe(appointment.getReason(), "Not provided"));
        // status accept reject
        TextView statusView = view.findViewById(R.id.tvAppointmentStatus);
        String status = safe(appointment.getStatus(), "pending").toLowerCase(Locale.ROOT);
        statusView.setText(status.toUpperCase(Locale.ROOT));
        // change stauus background
        if ("accepted".equals(status)) statusView.setBackgroundResource(R.drawable.status_accepted);
        else if ("rejected".equals(status) || "cancelled".equals(status)) statusView.setBackgroundResource(R.drawable.status_rejected);
        else if ("completed".equals(status)) statusView.setBackgroundResource(R.drawable.status_completed);
        else statusView.setBackgroundResource(R.drawable.status_pending);

        Button primary = view.findViewById(R.id.btnAppointmentPrimary);
        Button secondary = view.findViewById(R.id.btnAppointmentSecondary);
        primary.setVisibility(View.GONE);
        secondary.setVisibility(View.GONE);
        // Show buttons only for pending doctor appointments
        if (mode == Mode.DOCTOR && "pending".equals(status)) {
            primary.setText("Approve");
            secondary.setText("Cancel");
            primary.setVisibility(View.VISIBLE);
            secondary.setVisibility(View.VISIBLE);
            primary.setOnClickListener(v -> listener.onPrimaryAction(appointment));
            secondary.setOnClickListener(v -> listener.onSecondaryAction(appointment));
        }
        // Clicking the entire appointment
        view.setOnClickListener(v -> listener.onAppointmentClick(appointment));
        return view;
    }
// The safe() method
    private String safe(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
