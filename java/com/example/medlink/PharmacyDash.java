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

public class PharmacyDash extends AppCompatActivity {

    private View dashboardContent;
    private View loadingContainer;
    private View errorContainer;
    private TextView txtPharmacyName;
    private TextView txtLicenseNo;
    private TextView txtOwner;
    private TextView txtAddress;
    private TextView txtPharmacyPhone;
    private TextView txtPharmacyEmail;
    private TextView txtPharmacyError;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_dash);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        dashboardContent = findViewById(R.id.pharmacyDashboardContent);
        loadingContainer = findViewById(R.id.pharmacyLoadingContainer);
        errorContainer = findViewById(R.id.pharmacyErrorContainer);

        txtPharmacyName = findViewById(R.id.txtPharmacyName);
        txtLicenseNo = findViewById(R.id.txtLicenseNo);
        txtOwner = findViewById(R.id.txtOwner);
        txtAddress = findViewById(R.id.txtAddress);
        txtPharmacyPhone = findViewById(R.id.txtPharmacyPhone);
        txtPharmacyEmail = findViewById(R.id.txtPharmacyEmail);
        txtPharmacyError = findViewById(R.id.txtPharmacyError);

        findViewById(R.id.btnRetryPharmacy).setOnClickListener(v -> loadProfile());

        findViewById(R.id.btnLogoutPharmacy).setOnClickListener(
                v -> SessionNavigator.signOutAndOpenLogin(this));

        findViewById(R.id.btnPatientPrescriptions).setOnClickListener(
                v -> startActivity(new Intent(this, PharmacyRequestsActivity.class)));

        findViewById(R.id.btnPharmacyProfile).setOnClickListener(
                v -> startActivity(new Intent(this, PharmacyProfileActivity.class)));



        loadProfile();   // temporarily comment this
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
                        Toast.makeText(this, "Your account is not authorized as a pharmacy.", Toast.LENGTH_LONG).show();
                        SessionNavigator.signOutAndOpenLogin(this);
                        return;
                    }

                    txtPharmacyName.setText(valueOrDefault(
                            documentSnapshot.getString("pharmacyName"), "Pharmacy"));
                    txtLicenseNo.setText("Licence No: " + valueOrDefault(
                            documentSnapshot.getString("licenseNo"), "Not provided"));
                    txtOwner.setText("Owner: " + valueOrDefault(
                            documentSnapshot.getString("owner"), "Not provided"));
                    txtAddress.setText("Address: " + valueOrDefault(
                            documentSnapshot.getString("address"), "Not provided"));
                    txtPharmacyPhone.setText("Phone: " + valueOrDefault(
                            documentSnapshot.getString("phone"), "Not provided"));
                    txtPharmacyEmail.setText("Email: " + valueOrDefault(
                            documentSnapshot.getString("email"), "Not provided"));
                    syncDirectory(currentUser.getUid(), documentSnapshot.getString("pharmacyName"),
                            documentSnapshot.getString("phone"), documentSnapshot.getString("address"),
                            documentSnapshot.getString("licenseNo"));
                    showContent();
                })
                .addOnFailureListener(e -> showError("Could not load your profile. Check your connection and retry."));
    }

    private boolean hasExpectedRole(String role) {
        return role != null && "pharmacy".equals(role.trim().toLowerCase(Locale.ROOT));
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
        txtPharmacyError.setText(message);
        errorContainer.setVisibility(View.VISIBLE);
    }

    /** Backfills only safe directory fields for pharmacies registered before this collection existed. */
    private void syncDirectory(String uid, String name, String phone, String address, String license) {
        java.util.HashMap<String, Object> directory = new java.util.HashMap<>();
        directory.put("pharmacyUid", uid);
        directory.put("name", valueOrDefault(name, "Pharmacy"));
        directory.put("phone", valueOrDefault(phone, "Not provided"));
        directory.put("address", valueOrDefault(address, "Not provided"));
        directory.put("license", valueOrDefault(license, "Not provided"));
        directory.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        db.collection("pharmacies").document(uid).set(directory);
    }


}
