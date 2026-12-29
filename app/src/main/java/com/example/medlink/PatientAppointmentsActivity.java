package com.example.medlink;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PatientAppointmentsActivity extends AppCompatActivity {
    private final List<Appointment> appointments = new ArrayList<>();
    private AppointmentAdapter adapter;
    private View loading, error, list;
    private TextView empty, errorText;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_appointments);
        auth = FirebaseAuth.getInstance(); db = FirebaseFirestore.getInstance();
        loading = findViewById(R.id.patientAppointmentsLoading);
        error = findViewById(R.id.patientAppointmentsError);
        list = findViewById(R.id.listPatientAppointments);
        empty = findViewById(R.id.tvPatientAppointmentsEmpty);
        errorText = findViewById(R.id.tvPatientAppointmentsError);
        adapter = new AppointmentAdapter(this, appointments, AppointmentAdapter.Mode.PATIENT,
                new AppointmentAdapter.AppointmentActionListener() {
                    @Override public void onPrimaryAction(Appointment appointment) { }
                    @Override public void onSecondaryAction(Appointment appointment) { }
                    @Override public void onAppointmentClick(Appointment appointment) { }
                });
        ((ListView) list).setAdapter(adapter);
        findViewById(R.id.btnBackFromPatientAppointments).setOnClickListener(v -> finish());
        findViewById(R.id.btnRetryPatientAppointments).setOnClickListener(v -> verifyAndLoad());
        verifyAndLoad();
    }

    @Override protected void onResume() { super.onResume(); if (auth != null && appointments.size() > 0) verifyAndLoad(); }

    private void verifyAndLoad() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { SessionNavigator.openLogin(this); return; }
        showLoading();
        db.collection("users").document(user.getUid()).get().addOnSuccessListener(profile -> {
            String role = profile.getString("role");
            if (!profile.exists() || role == null || !"patient".equals(role.trim().toLowerCase(Locale.ROOT))) {
                Toast.makeText(this, "Only patient accounts can view appointments.", Toast.LENGTH_LONG).show();
                SessionNavigator.signOutAndOpenLogin(this); return;
            }
            db.collection("appointments").whereEqualTo("patientUid", user.getUid())
                    .orderBy("createdAt", Query.Direction.DESCENDING).get()
                    .addOnSuccessListener(results -> {
                        appointments.clear();
                        for (com.google.firebase.firestore.DocumentSnapshot document : results.getDocuments()) {
                            Appointment appointment = document.toObject(Appointment.class);
                            if (appointment != null) appointments.add(appointment);
                        }
                        adapter.notifyDataSetChanged(); showList();
                        empty.setVisibility(appointments.isEmpty() ? View.VISIBLE : View.GONE);
                    }).addOnFailureListener(e -> showError("Could not load appointments. Check your connection and retry."));
        }).addOnFailureListener(e -> showError("Could not verify your profile. Check your connection and retry."));
    }

    private void showLoading() { loading.setVisibility(View.VISIBLE); error.setVisibility(View.GONE); list.setVisibility(View.GONE); empty.setVisibility(View.GONE); }
    private void showList() { loading.setVisibility(View.GONE); error.setVisibility(View.GONE); list.setVisibility(View.VISIBLE); }
    private void showError(String message) { loading.setVisibility(View.GONE); list.setVisibility(View.GONE); empty.setVisibility(View.GONE); errorText.setText(message); error.setVisibility(View.VISIBLE); }
}
