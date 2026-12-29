package com.example.medlink;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class PatientDash extends AppCompatActivity {
// variables
    private View dashboardContent;
    private View loadingContainer;
    private View errorContainer;
    private TextView txtPatientName;
    private TextView txtPatientId;
    private TextView txtPatientPhone;
    private TextView txtPatientEmail;
    private TextView txtPatientError;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dash);// show xml
//initialize  Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
// Views Connect Java variables to XML views
        dashboardContent = findViewById(R.id.patientDashboardContent);
        loadingContainer = findViewById(R.id.patientLoadingContainer);
        errorContainer = findViewById(R.id.patientErrorContainer);
        txtPatientName = findViewById(R.id.txtPatientName);
        txtPatientId = findViewById(R.id.txtPatientId);
        txtPatientPhone = findViewById(R.id.txtPatientPhone);
        txtPatientEmail = findViewById(R.id.txtPatientEmail);
        txtPatientError = findViewById(R.id.txtPatientError);

        findViewById(R.id.btnRetryPatient).setOnClickListener(v -> loadProfile());// profile failed to load and the patient presses Retry, it calls
        findViewById(R.id.btnLogoutPatient).setOnClickListener(
                v -> SessionNavigator.signOutAndOpenLogin(this));// logout
        findViewById(R.id.btnFindDoctor).setOnClickListener(// find doctor
                v -> startActivity(new Intent(this, DoctorListActivity.class)));
        findViewById(R.id.btnPatientAppointments).setOnClickListener(// patient appointmrnt
                v -> startActivity(new Intent(this, PatientAppointmentsActivity.class)));
        // All three call the same method:openFeature(...)
        findViewById(R.id.btnPatientReports).setOnClickListener(v -> openFeature("patient_reports"));
        findViewById(R.id.btnPatientHistory).setOnClickListener(v -> openFeature("patient_history"));
        findViewById(R.id.btnPatientPrescriptions).setOnClickListener(v -> openFeature("patient_prescriptions"));
        findViewById(R.id.btnPatientProfile).setOnClickListener(
                v -> startActivity(new Intent(this, PatientProfileActivity.class)));

        loadProfile();
    }
// main database part check parient doctor or pharmacu
    private void loadProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();// Who is currently logged in
        if (currentUser == null) {
            SessionNavigator.openLogin(this);
            return;
        }

        showLoading();
        db.collection("users")// Get the patient's Firestore document
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    // Check the user exists AND is a patient
                    if (!documentSnapshot.exists() || !hasExpectedRole(documentSnapshot.getString("role"))) {
                        Toast.makeText(this, "Your account is not authorized as a patient.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }

                    txtPatientName.setText(valueOrDefault(documentSnapshot.getString("name"), "Patient"));
                    txtPatientId.setText("Patient ID: " + valueOrDefault(
                            documentSnapshot.getString("patientId"), "Not provided"));
                    txtPatientPhone.setText("Phone: " + valueOrDefault(
                            documentSnapshot.getString("phone"), "Not provided"));
                    txtPatientEmail.setText("Email: " + valueOrDefault(
                            documentSnapshot.getString("email"), "Not provided"));
                    showContent();
                })
                .addOnFailureListener(e -> showError("Could not load your profile. Check your connection and retry."));
    }
// T true or fallsehis returns either
    private boolean hasExpectedRole(String role) {
        return role != null && "patient".equals(role.trim().toLowerCase(Locale.ROOT));
    }
// This prevents empty information from looking broken phone = null
    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void showLoading() {
        dashboardContent.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        loadingContainer.setVisibility(View.VISIBLE);
    }
// After everything is loaded
    private void showContent() {
        loadingContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        dashboardContent.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        loadingContainer.setVisibility(View.GONE);
        dashboardContent.setVisibility(View.GONE);
        txtPatientError.setText(message);
        errorContainer.setVisibility(View.VISIBLE);
    }
// Instead of creating three separate Activities, use one DataFeatureActivity and tell it which feature to open
    private void openFeature(String mode) {
        Intent intent = new Intent(this, DataFeatureActivity.class);
        intent.putExtra(DataFeatureActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }

}
