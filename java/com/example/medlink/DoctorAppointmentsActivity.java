package com.example.medlink;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DoctorAppointmentsActivity extends AppCompatActivity {
    private final List<Appointment> appointments = new ArrayList<>();
    private AppointmentAdapter adapter;
    private View loading, error, list;
    private TextView empty, errorText;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_appointments);

        // Initialize Firebase Authentication and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Connect layout views with Java variables
        loading = findViewById(R.id.doctorAppointmentsLoading);
        error = findViewById(R.id.doctorAppointmentsError);
        list = findViewById(R.id.listDoctorAppointments);
        empty = findViewById(R.id.tvDoctorAppointmentsEmpty);
        errorText = findViewById(R.id.tvDoctorAppointmentsError);

        // Create adapter to display doctor appointments
        adapter = new AppointmentAdapter(this, appointments, AppointmentAdapter.Mode.DOCTOR,
                new AppointmentAdapter.AppointmentActionListener() {
                    @Override public void onPrimaryAction(Appointment appointment) { updateStatus(appointment, "accepted"); } // Accept appointment
                    @Override public void onSecondaryAction(Appointment appointment) { updateStatus(appointment, "rejected"); } // Reject appointment
                    @Override public void onAppointmentClick(Appointment appointment) {
                        // Open patient profile when an appointment is clicked
                        Intent intent = new Intent(DoctorAppointmentsActivity.this, DoctorPatientProfileActivity.class);
                        intent.putExtra(DoctorPatientProfileActivity.EXTRA_PATIENT_UID, appointment.getPatientUid());
                        startActivity(intent);
                    }
                });
        ((ListView) list).setAdapter(adapter);//Give adapter to ListView

        // Back button closes the current activity
        findViewById(R.id.btnBackFromDoctorAppointments).setOnClickListener(v -> finish());

        // Retry button reloads appointments
        findViewById(R.id.btnRetryDoctorAppointments).setOnClickListener(v -> verifyAndLoad());

        // Verify doctor account and load appointments
        verifyAndLoad();
    }

    @Override protected void onResume() { super.onResume(); if (auth != null && !appointments.isEmpty()) verifyAndLoad(); }

    private void verifyAndLoad() {
        // Get currently logged-in Firebase user
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { SessionNavigator.openLogin(this); return; }

        // Show loading screen while checking account and appointments
        showLoading();

        // Verify the user's profile and role
        db.collection("users").document(user.getUid()).get().addOnSuccessListener(profile -> {
            String role = profile.getString("role");

            // Allow only users with the doctor role
            if (!profile.exists() || role == null || !"doctor".equals(role.trim().toLowerCase(Locale.ROOT))) {
                Toast.makeText(this, "Only doctor accounts can view appointments.", Toast.LENGTH_LONG).show();
                SessionNavigator.signOutAndOpenLogin(this); return;
            }

            // Load appointments belonging to the logged-in doctor
            db.collection("appointments").whereEqualTo("doctorUid", user.getUid())
                    .orderBy("createdAt", Query.Direction.DESCENDING).get()
                    .addOnSuccessListener(results -> {
                        // Clear old data before adding the latest appointments
                        appointments.clear();

                        // Convert Firestore documents into Appointment objects
                        for (com.google.firebase.firestore.DocumentSnapshot document : results.getDocuments()) {
                            Appointment appointment = document.toObject(Appointment.class);
                            if (appointment != null) appointments.add(appointment);
                        }

                        // Refresh the ListView with new appointment data
                        adapter.notifyDataSetChanged(); showList();

                        // Show empty message when there are no appointments
                        empty.setVisibility(appointments.isEmpty() ? View.VISIBLE : View.GONE);
                    }).addOnFailureListener(e -> showError("Could not load appointments. Check your connection and retry."));
        }).addOnFailureListener(e -> showError("Could not verify your profile. Check your connection and retry."));
    }

    private void updateStatus(Appointment appointment, String newStatus) {
        // Check that a user is currently logged in
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { SessionNavigator.openLogin(this); return; }

        // Update only appointments that are currently pending
        if (appointment.getAppointmentId() == null || !"pending".equals(appointment.getStatus())) return;

        // Prepare appointment status changes
        Map<String, Object> changes = new HashMap<>();
        changes.put("status", newStatus);
        changes.put("updatedAt", FieldValue.serverTimestamp());

        // Reject appointment without creating a doctor-patient link
        if (!"accepted".equals(newStatus)) {
            db.collection("appointments").document(appointment.getAppointmentId()).update(changes)
                    .addOnSuccessListener(unused -> { Toast.makeText(this, "Appointment rejected.", Toast.LENGTH_SHORT).show(); verifyAndLoad(); })
                    .addOnFailureListener(e -> Toast.makeText(this, "Could not update appointment: " + e.getMessage(), Toast.LENGTH_LONG).show());
            return;
        }

        // Create a unique ID for the patient-doctor relationship
        String linkId = appointment.getPatientUid() + "_" + user.getUid();

        // Store patient-doctor relationship information
        Map<String, Object> link = new HashMap<>();
        link.put("patientUid", appointment.getPatientUid());
        link.put("doctorUid", user.getUid());
        link.put("appointmentId", appointment.getAppointmentId());
        link.put("createdAt", FieldValue.serverTimestamp());

        // Use a batch to update appointment and create link together
        WriteBatch batch = db.batch();
        batch.update(db.collection("appointments").document(appointment.getAppointmentId()), changes);
        batch.set(db.collection("patientDoctorLinks").document(linkId), link);

        // Commit both Firestore operations
        batch.commit()
                .addOnSuccessListener(unused -> { Toast.makeText(this, "Appointment accepted.", Toast.LENGTH_SHORT).show(); verifyAndLoad(); })
                .addOnFailureListener(e -> Toast.makeText(this, "Could not accept appointment: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // Show loading state and hide other states
    private void showLoading() { loading.setVisibility(View.VISIBLE); error.setVisibility(View.GONE); list.setVisibility(View.GONE); empty.setVisibility(View.GONE); }

    // Show appointment list
    private void showList() { loading.setVisibility(View.GONE); error.setVisibility(View.GONE); list.setVisibility(View.VISIBLE); }

    // Show error message and hide other states
    private void showError(String message) { loading.setVisibility(View.GONE); list.setVisibility(View.GONE); empty.setVisibility(View.GONE); errorText.setText(message); error.setVisibility(View.VISIBLE); }
}

