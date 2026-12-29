package com.example.medlink;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class pharmacy_register extends AppCompatActivity {

    EditText etPharmacyName, etLicense, etOwner,
            etAddress, etPhone,
            etEmail, etPassword,
            etConfirmPassword;

    Button btnRegisterPharmacy, btnBackToLogin;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etPharmacyName = findViewById(R.id.etPharmacyName);
        etLicense = findViewById(R.id.etLicense);
        etOwner = findViewById(R.id.etOwner);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegisterPharmacy = findViewById(R.id.btnRegisterPharmacy);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        btnRegisterPharmacy.setOnClickListener(v -> registerPharmacy());

        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(pharmacy_register.this, login.class));
            finish();
        });
    }

    private void registerPharmacy() {

        String pharmacyName = etPharmacyName.getText().toString().trim();
        String license = etLicense.getText().toString().trim();
        String owner = etOwner.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (pharmacyName.isEmpty()) {
            etPharmacyName.setError("Enter pharmacy name");
            etPharmacyName.requestFocus();
            return;
        }
        if (license.isEmpty()) {
            etLicense.setError("Enter license number");
            etLicense.requestFocus();
            return;
        }
        if (owner.isEmpty()) {
            etOwner.setError("Enter owner name");
            etOwner.requestFocus();
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Enter pharmacy address");
            etAddress.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Enter phone number");
            etPhone.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Enter a password");
            etPassword.requestFocus();
            return;
        }
        if (confirm.isEmpty()) {
            etConfirmPassword.setError("Confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        setSubmitting(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    FirebaseUser newUser = task.isSuccessful() && task.getResult() != null
                            ? task.getResult().getUser()
                            : null;
                    if (newUser != null) {
                        String uid = newUser.getUid();

                        HashMap<String, Object> pharmacy = new HashMap<>();
                        pharmacy.put("uid", uid);
                        pharmacy.put("pharmacyName", pharmacyName);
                        pharmacy.put("licenseNo", license);
                        pharmacy.put("owner", owner);
                        pharmacy.put("address", address);
                        pharmacy.put("phone", phone);
                        pharmacy.put("email", email);
                        pharmacy.put("role", "pharmacy");
                        pharmacy.put("createdAt", FieldValue.serverTimestamp());

                        db.collection("users")
                                .document(uid)
                                .set(pharmacy)
                                .addOnSuccessListener(unused -> {
                                    HashMap<String, Object> directory = new HashMap<>();
                                    directory.put("pharmacyUid", uid);
                                    directory.put("name", pharmacyName);
                                    directory.put("phone", phone);
                                    directory.put("address", address);
                                    directory.put("license", license);
                                    directory.put("updatedAt", FieldValue.serverTimestamp());
                                    db.collection("pharmacies").document(uid).set(directory)
                                            .addOnSuccessListener(ignored -> {
                                                mAuth.signOut();
                                                Toast.makeText(this, "Pharmacy registration successful. Please log in.", Toast.LENGTH_LONG).show();
                                                openLogin();
                                            })
                                            .addOnFailureListener(e -> {
                                                mAuth.signOut(); setSubmitting(false);
                                                Toast.makeText(this, "Profile was created, but the pharmacy directory could not be saved: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    mAuth.signOut();
                                    setSubmitting(false);
                                    String detail = e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unknown database error";
                                    Toast.makeText(this,
                                            "Authentication account was created, but the pharmacy profile could not be saved. "
                                                    + "This account is incomplete. Please contact support. Details: " + detail,
                                            Toast.LENGTH_LONG).show();
                                });
                    } else {
                        setSubmitting(false);
                        String detail = task.getException() != null
                                && task.getException().getMessage() != null
                                ? task.getException().getMessage()
                                : "Unknown authentication error";
                        Toast.makeText(this,
                                "Pharmacy registration failed: " + detail,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setSubmitting(boolean submitting) {
        btnRegisterPharmacy.setEnabled(!submitting);
        btnRegisterPharmacy.setText(submitting ? "Registering..." : "Register Pharmacy");
    }

    private void openLogin() {
        Intent intent = new Intent(this, login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
