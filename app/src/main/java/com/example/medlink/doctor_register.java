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

public class doctor_register extends AppCompatActivity {

    EditText etDoctorName, etRegNo, etSpecialization,
            etHospital, etDoctorPhone,
            etDoctorEmail, etDoctorPassword,
            etDoctorConfirmPassword;

    Button btnRegisterDoctor, btnBackToLogin;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etDoctorName = findViewById(R.id.etDoctorName);
        etRegNo = findViewById(R.id.etRegNo);
        etSpecialization = findViewById(R.id.etSpecialization);
        etHospital = findViewById(R.id.etHospital);
        etDoctorPhone = findViewById(R.id.etDoctorPhone);
        etDoctorEmail = findViewById(R.id.etDoctorEmail);
        etDoctorPassword = findViewById(R.id.etDoctorPassword);
        etDoctorConfirmPassword = findViewById(R.id.etDoctorConfirmPassword);

        btnRegisterDoctor = findViewById(R.id.btnRegisterDoctor);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        btnRegisterDoctor.setOnClickListener(v -> registerDoctor());
        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(doctor_register.this, login.class));
            finish();
        });
    }

    private void registerDoctor() {

        String name = etDoctorName.getText().toString().trim();
        String regNo = etRegNo.getText().toString().trim();
        String specialization = etSpecialization.getText().toString().trim();
        String hospital = etHospital.getText().toString().trim();
        String phone = etDoctorPhone.getText().toString().trim();
        String email = etDoctorEmail.getText().toString().trim();
        String password = etDoctorPassword.getText().toString().trim();
        String confirm = etDoctorConfirmPassword.getText().toString().trim();

        // ===== VALIDATION =====
        if (name.isEmpty()) {
            etDoctorName.setError("Enter your full name");
            etDoctorName.requestFocus();
            return;
        }
        if (regNo.isEmpty()) {
            etRegNo.setError("Enter registration number");
            etRegNo.requestFocus();
            return;
        }
        if (specialization.isEmpty()) {
            etSpecialization.setError("Enter specialization");
            etSpecialization.requestFocus();
            return;
        }
        if (hospital.isEmpty()) {
            etHospital.setError("Enter hospital/clinic name");
            etHospital.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            etDoctorPhone.setError("Enter phone number");
            etDoctorPhone.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etDoctorEmail.setError("Enter email");
            etDoctorEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etDoctorEmail.setError("Enter a valid email address");
            etDoctorEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etDoctorPassword.setError("Enter password");
            etDoctorPassword.requestFocus();
            return;
        }
        if (confirm.isEmpty()) {
            etDoctorConfirmPassword.setError("Confirm your password");
            etDoctorConfirmPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            etDoctorConfirmPassword.setError("Passwords do not match");
            etDoctorConfirmPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etDoctorPassword.setError("Password must be at least 6 characters");
            etDoctorPassword.requestFocus();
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

                        HashMap<String, Object> doctor = new HashMap<>();
                        doctor.put("uid", uid);
                        doctor.put("name", name);
                        doctor.put("registrationNo", regNo);
                        doctor.put("specialization", specialization);
                        doctor.put("hospital", hospital);
                        doctor.put("phone", phone);
                        doctor.put("email", email);
                        doctor.put("role", "doctor");
                        doctor.put("createdAt", FieldValue.serverTimestamp());

                        db.collection("users")
                                .document(uid)
                                .set(doctor)
                                .addOnSuccessListener(unused -> {
                                    mAuth.signOut();
                                    Toast.makeText(this,
                                            "Doctor registration successful. Please log in.",
                                            Toast.LENGTH_LONG).show();
                                    openLogin();
                                })
                                .addOnFailureListener(e -> {
                                    mAuth.signOut();
                                    setSubmitting(false);
                                    String detail = e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unknown database error";
                                    Toast.makeText(this,
                                            "Authentication account was created, but the doctor profile could not be saved. "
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
                                "Doctor registration failed: " + detail,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setSubmitting(boolean submitting) {
        btnRegisterDoctor.setEnabled(!submitting);
        btnRegisterDoctor.setText(submitting ? "Registering..." : "Register Doctor");
    }

    private void openLogin() {
        Intent intent = new Intent(this, login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
