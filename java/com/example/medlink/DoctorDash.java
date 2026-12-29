package com.example.medlink;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class DoctorDash extends AppCompatActivity {

    private View dashboardContent;
    private View loadingContainer;
    private View errorContainer;
    private TextView txtDoctorName;
    private TextView txtRegistrationNo;
    private TextView txtSpecialization;
    private TextView txtHospital;
    private TextView txtDoctorPhone;
    private TextView txtDoctorEmail;
    private TextView txtDoctorError;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dash);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        dashboardContent = findViewById(R.id.doctorDashboardContent);
        loadingContainer = findViewById(R.id.doctorLoadingContainer);
        errorContainer = findViewById(R.id.doctorErrorContainer);
        txtDoctorName = findViewById(R.id.txtDoctorName);
        txtRegistrationNo = findViewById(R.id.txtRegistrationNo);
        txtSpecialization = findViewById(R.id.txtSpecialization);
        txtHospital = findViewById(R.id.txtHospital);
        txtDoctorPhone = findViewById(R.id.txtDoctorPhone);
        txtDoctorEmail = findViewById(R.id.txtDoctorEmail);
        txtDoctorError = findViewById(R.id.txtDoctorError);

        findViewById(R.id.btnRetryDoctor).setOnClickListener(v -> loadProfile());
        findViewById(R.id.btnLogoutDoctor).setOnClickListener(
                v -> SessionNavigator.signOutAndOpenLogin(this));
        findViewById(R.id.btnDoctorAppointments).setOnClickListener(
                v -> startActivity(new Intent(this, DoctorAppointmentsActivity.class)));
        findViewById(R.id.btnDoctorRegisterPatient).setOnClickListener(v -> openFeature("doctor_register"));
        findViewById(R.id.btnDoctorPrescriptions).setOnClickListener(v -> startActivity(new Intent(this, DoctorPrescriptionsActivity.class)));
        findViewById(R.id.btnDoctorBills).setOnClickListener(v -> startActivity(new Intent(this, DoctorBillsActivity.class)));
        findViewById(R.id.btnDoctorProfile).setOnClickListener(v -> startActivity(new Intent(this, DoctorOwnProfileActivity.class)));

        loadProfile();
    }

    private void loadProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            SessionNavigator.openLogin(this);
            return;
        }

        showLoading();
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists() || !hasExpectedRole(documentSnapshot.getString("role"))) {
                        Toast.makeText(this, "Your account is not authorized as a doctor.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }

                    txtDoctorName.setText("Dr. " + valueOrDefault(
                            documentSnapshot.getString("name"), "Doctor"));
                    txtRegistrationNo.setText("Registration No: " + valueOrDefault(
                            documentSnapshot.getString("registrationNo"), "Not provided"));
                    txtSpecialization.setText("Specialization: " + valueOrDefault(
                            documentSnapshot.getString("specialization"), "Not provided"));
                    txtHospital.setText("Hospital / Clinic: " + valueOrDefault(
                            documentSnapshot.getString("hospital"), "Not provided"));
                    txtDoctorPhone.setText("Phone: " + valueOrDefault(
                            documentSnapshot.getString("phone"), "Not provided"));
                    txtDoctorEmail.setText("Email: " + valueOrDefault(
                            documentSnapshot.getString("email"), "Not provided"));
                    showContent();
                })
                .addOnFailureListener(e -> showError("Could not load your profile. Check your connection and retry."));
    }

    private boolean hasExpectedRole(String role) {
        return role != null && "doctor".equals(role.trim().toLowerCase(Locale.ROOT));
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void showLoading() {
        dashboardContent.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        loadingContainer.setVisibility(View.VISIBLE);
    }

    private void showContent() {
        loadingContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        dashboardContent.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        loadingContainer.setVisibility(View.GONE);
        dashboardContent.setVisibility(View.GONE);
        txtDoctorError.setText(message);
        errorContainer.setVisibility(View.VISIBLE);
    }

    private void openFeature(String mode) {
        Intent intent = new Intent(this, DataFeatureActivity.class);
        intent.putExtra(DataFeatureActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }

}
