package com.example.medlink;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookAppointmentActivity extends AppCompatActivity {
    private TextView tvDoctorInfo;
    private EditText etReason;
    private Button btnSelectDate, btnSelectTime, btnBookAppointment;
    private String selectedDate = "", selectedTime = "", doctorUid, doctorName, patientName;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        // xml variables
        tvDoctorInfo = findViewById(R.id.tvDoctorInfo);
        etReason = findViewById(R.id.etReason);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnSelectTime.setOnClickListener(v -> showTimePicker());
        btnBookAppointment.setOnClickListener(v -> bookAppointment());
        setBookingEnabled(false);
        verifyProfiles();// This starts the verification process
    }

    private void verifyProfiles() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) { SessionNavigator.openLogin(this); return; }

        SharedPreferences preferences = getSharedPreferences("patient_selection", MODE_PRIVATE);
        doctorUid = preferences.getString("selectedDoctorUid", null);
        // no select doctor
        if (doctorUid == null || doctorUid.trim().isEmpty()) {
            showError("Select a doctor before booking an appointment.");
            return;
        }
        tvDoctorInfo.setText("Verifying doctor...");
        db.collection("users").document(currentUser.getUid()).get()
                .addOnSuccessListener(patient -> {
                    String role = patient.getString("role");
                    if (!patient.exists() || role == null || !"patient".equals(role.trim().toLowerCase(Locale.ROOT))) {
                        Toast.makeText(this, "Only patient accounts can book appointments.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }
                    patientName = valueOrDefault(patient.getString("name"), "Patient");
                    loadSelectedDoctor();
                })
                .addOnFailureListener(e -> showError("Could not verify your profile. Check your connection and retry."));
    }
    private void loadSelectedDoctor() {
// Verify patient profile
        db.collection("users")
                .document(doctorUid)
                .get()
                .addOnSuccessListener(doctor -> {
                    String role = doctor.getString("role");
                    if (!doctor.exists() || role == null || !"doctor".equals(role.trim().toLowerCase(Locale.ROOT))) {
                        showError("The selected doctor is no longer available.");
                        return;
                    }
               // Display doctor information
                    doctorName = valueOrDefault(doctor.getString("name"), "Doctor");
                    tvDoctorInfo.setText("Dr. " + doctorName + "\n"
                            + valueOrDefault(doctor.getString("specialization"), "Specialization not provided") + "\n"
                            + valueOrDefault(doctor.getString("hospital"), "Hospital not provided"));
                    setBookingEnabled(true);
                })
                .addOnFailureListener(e -> showError("Could not load the selected doctor. Check your connection and retry."));
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, day) -> {
        // Patient selects a date
            selectedDate = String.format(Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day);
            btnSelectDate.setText("Date: " + selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        // Prevent selecting past dates
        picker.getDatePicker().setMinDate(System.currentTimeMillis());
        picker.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            selectedTime = String.format(Locale.ROOT, "%02d:%02d", hour, minute);
            btnSelectTime.setText("Time: " + selectedTime);
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void bookAppointment() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) { SessionNavigator.openLogin(this); return; }
        String reason = etReason.getText().toString().trim();
        // validating
        if (selectedDate.isEmpty()) { Toast.makeText(this, "Please select a date.", Toast.LENGTH_SHORT).show(); return; }
        if (selectedTime.isEmpty()) { Toast.makeText(this, "Please select a time.", Toast.LENGTH_SHORT).show(); return; }
        if (reason.isEmpty()) { etReason.setError("Enter a reason for the visit."); return; }

        btnBookAppointment.setEnabled(false);
        btnBookAppointment.setText("Creating appointment...");
        DocumentReference reference = db.collection("appointments").document();
        Map<String, Object> appointment = new HashMap<>();
        appointment.put("appointmentId", reference.getId());
        appointment.put("patientUid", currentUser.getUid());
        appointment.put("patientName", patientName);
        appointment.put("doctorUid", doctorUid);
        appointment.put("doctorName", doctorName);
        appointment.put("date", selectedDate);
        appointment.put("time", selectedTime);
        appointment.put("reason", reason);
        appointment.put("status", "pending");
        appointment.put("createdAt", FieldValue.serverTimestamp());
        appointment.put("updatedAt", FieldValue.serverTimestamp());
        reference.set(appointment)
                .addOnSuccessListener(unused -> { Toast.makeText(this, "Appointment created successfully.", Toast.LENGTH_LONG).show(); finish(); })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Could not create appointment: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnBookAppointment.setText("Confirm Booking");
                    btnBookAppointment.setEnabled(true);
                });
    }

    private void setBookingEnabled(boolean enabled) {
        btnSelectDate.setEnabled(enabled); btnSelectTime.setEnabled(enabled); btnBookAppointment.setEnabled(enabled);
        if (enabled) btnBookAppointment.setText("Confirm Booking");
    }
    private void showError(String message) { tvDoctorInfo.setText(message); Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
    private String valueOrDefault(String value, String fallback) { return value == null || value.trim().isEmpty() ? fallback : value; }
}
