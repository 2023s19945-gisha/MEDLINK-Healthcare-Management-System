package com.example.medlink;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class DoctorProfileActivity extends AppCompatActivity {

    public static final String EXTRA_DOCTOR_UID = "doctorUid";
    private String doctorUid;
    private String doctorName = "Doctor";
    private View profileContent;
    private View loadingContainer;
    private View errorContainer;
    private TextView txtDoctorProfileError;
    private Button btnSelectDoctor;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        doctorUid = getIntent().getStringExtra(EXTRA_DOCTOR_UID);
        profileContent = findViewById(R.id.doctorProfileContent);
        loadingContainer = findViewById(R.id.doctorProfileLoadingContainer);
        errorContainer = findViewById(R.id.doctorProfileErrorContainer);
        txtDoctorProfileError = findViewById(R.id.txtDoctorProfileError);
        btnSelectDoctor = findViewById(R.id.btnSelectDoctor);

        findViewById(R.id.btnBackFromDoctorProfile).setOnClickListener(v -> finish());
        findViewById(R.id.btnRetryDoctorProfile).setOnClickListener(v -> verifyPatientAndLoadDoctor());
        btnSelectDoctor.setOnClickListener(v -> selectDoctor());

        verifyPatientAndLoadDoctor();
    }

    private void verifyPatientAndLoadDoctor() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            SessionNavigator.openLogin(this);
            return;
        }
        if (doctorUid == null || doctorUid.trim().isEmpty()) {
            showError("No doctor was selected.");
            return;
        }

        showLoading();
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(profile -> {
                    String role = profile.getString("role");
                    if (!profile.exists() || role == null
                            || !"patient".equals(role.trim().toLowerCase(Locale.ROOT))) {
                        Toast.makeText(this, "Only patient accounts can view doctor profiles.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }
                    loadDoctor();
                })
                .addOnFailureListener(e -> showError("Could not verify your profile. Check your connection and retry."));
    }

    private void loadDoctor() {
        db.collection("users")
                .document(doctorUid)
                .get()
                .addOnSuccessListener(document -> {
                    String role = document.getString("role");
                    if (!document.exists() || role == null
                            || !"doctor".equals(role.trim().toLowerCase(Locale.ROOT))) {
                        showError("The selected doctor is not available.");
                        return;
                    }

                    doctorName = valueOrDefault(document.getString("name"), "Doctor");
                    ((TextView) findViewById(R.id.txtDoctorProfileName)).setText("Dr. " + doctorName);
                    ((TextView) findViewById(R.id.txtDoctorProfileRegistrationNo)).setText("Registration No: "
                            + valueOrDefault(document.getString("registrationNo"), "Not provided"));
                    ((TextView) findViewById(R.id.txtDoctorProfileSpecialization)).setText("Specialization: "
                            + valueOrDefault(document.getString("specialization"), "Not provided"));
                    ((TextView) findViewById(R.id.txtDoctorProfileHospital)).setText("Hospital / Clinic: "
                            + valueOrDefault(document.getString("hospital"), "Not provided"));
                    ((TextView) findViewById(R.id.txtDoctorProfilePhone)).setText("Phone: "
                            + valueOrDefault(document.getString("phone"), "Not provided"));
                    ((TextView) findViewById(R.id.txtDoctorProfileEmail)).setText("Email: "
                            + valueOrDefault(document.getString("email"), "Not provided"));
                    showContent();
                })
                .addOnFailureListener(e -> showError("Could not load this doctor. Check your connection and retry."));
    }

    private void selectDoctor() {
        SharedPreferences preferences = getSharedPreferences("patient_selection", MODE_PRIVATE);
        preferences.edit().putString("selectedDoctorUid", doctorUid).apply();
        Toast.makeText(this, "Doctor selected successfully: Dr. " + doctorName, Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, BookAppointmentActivity.class));
    }

    private void showLoading() {
        profileContent.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        loadingContainer.setVisibility(View.VISIBLE);
    }

    private void showContent() {
        loadingContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        profileContent.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        loadingContainer.setVisibility(View.GONE);
        profileContent.setVisibility(View.GONE);
        txtDoctorProfileError.setText(message);
        errorContainer.setVisibility(View.VISIBLE);
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
