package com.example.medlink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DoctorListActivity extends AppCompatActivity {

    private final List<DoctorRecord> allDoctors = new ArrayList<>();
    private LinearLayout llDoctorsContainer;
    private View loadingContainer;
    private View errorContainer;
    private TextView tvNoDoctors;
    private TextView tvDoctorListError;
    private EditText etDoctorSearch;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_list);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        llDoctorsContainer = findViewById(R.id.llDoctorsContainer);
        tvNoDoctors = findViewById(R.id.tvNoDoctors);
        loadingContainer = findViewById(R.id.doctorListLoadingContainer);
        errorContainer = findViewById(R.id.doctorListErrorContainer);
        tvDoctorListError = findViewById(R.id.tvDoctorListError);
        etDoctorSearch = findViewById(R.id.etDoctorSearch);

        findViewById(R.id.btnBackFromDoctorList).setOnClickListener(v -> finish());
        findViewById(R.id.btnRetryDoctorList).setOnClickListener(v -> verifyPatientAndLoadDoctors());
        etDoctorSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                displayDoctors(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        verifyPatientAndLoadDoctors();
    }

    private void verifyPatientAndLoadDoctors() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            SessionNavigator.openLogin(this);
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
                        Toast.makeText(this, "Only patient accounts can view doctors.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }
                    loadDoctors();
                })
                .addOnFailureListener(e -> showError("Could not verify your profile. Check your connection and retry."));
    }

    private void loadDoctors() {
        db.collection("users")
                .whereEqualTo("role", "doctor")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    allDoctors.clear();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allDoctors.add(new DoctorRecord(
                                document.getId(),
                                document.getString("name"),
                                document.getString("specialization"),
                                document.getString("hospital"),
                                document.getString("registrationNo")
                        ));
                    }
                    showContent();
                    displayDoctors(etDoctorSearch.getText().toString());
                })
                .addOnFailureListener(e -> showError("Could not load doctors. Check your connection and retry."));
    }

    private void displayDoctors(String searchTerm) {
        if (llDoctorsContainer == null) {
            return;
        }
        String query = searchTerm == null ? "" : searchTerm.trim().toLowerCase(Locale.ROOT);
        llDoctorsContainer.removeAllViews();
        int visibleCount = 0;
        for (DoctorRecord doctor : allDoctors) {
            if (matches(doctor, query)) {
                addDoctorCard(doctor);
                visibleCount++;
            }
        }
        tvNoDoctors.setText(query.isEmpty() ? "No doctors registered yet" : "No matching doctors found");
        tvNoDoctors.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
    }

    private boolean matches(DoctorRecord doctor, String query) {
        return query.isEmpty()
                || lower(doctor.name).contains(query)
                || lower(doctor.specialization).contains(query)
                || lower(doctor.hospital).contains(query);
    }

    private void addDoctorCard(DoctorRecord doctor) {
        View card = getLayoutInflater().inflate(R.layout.item_doctor, llDoctorsContainer, false);
        ((TextView) card.findViewById(R.id.tvDoctorName)).setText("Dr. " + valueOrDefault(doctor.name, "Unknown"));
        ((TextView) card.findViewById(R.id.tvSpecialization)).setText(valueOrDefault(doctor.specialization, "Not provided"));
        ((TextView) card.findViewById(R.id.tvHospital)).setText(valueOrDefault(doctor.hospital, "Not provided"));
        ((TextView) card.findViewById(R.id.tvRegistrationNo)).setText("Registration No: "
                + valueOrDefault(doctor.registrationNo, "Not provided"));
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorProfileActivity.class);
            intent.putExtra(DoctorProfileActivity.EXTRA_DOCTOR_UID, doctor.uid);
            startActivity(intent);
        });
        llDoctorsContainer.addView(card);
    }

    private void showLoading() {
        loadingContainer.setVisibility(View.VISIBLE);
        errorContainer.setVisibility(View.GONE);
        tvNoDoctors.setVisibility(View.GONE);
        llDoctorsContainer.setVisibility(View.GONE);
    }

    private void showContent() {
        loadingContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        llDoctorsContainer.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        loadingContainer.setVisibility(View.GONE);
        llDoctorsContainer.setVisibility(View.GONE);
        tvNoDoctors.setVisibility(View.GONE);
        tvDoctorListError.setText(message);
        errorContainer.setVisibility(View.VISIBLE);
    }

    private String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private static class DoctorRecord {
        final String uid;
        final String name;
        final String specialization;
        final String hospital;
        final String registrationNo;

        DoctorRecord(String uid, String name, String specialization, String hospital,
                     String registrationNo) {
            this.uid = uid;
            this.name = name;
            this.specialization = specialization;
            this.hospital = hospital;
            this.registrationNo = registrationNo;
        }
    }
}
