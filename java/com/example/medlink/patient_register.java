package com.example.medlink;

import android.content.Intent;
import android.net.Uri;// Uri represents the location of the image selected from the phone
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;// The Spinner is your dropdown list
import android.widget.Toast;// small popup messages

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
// Firebase imports
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class patient_register extends AppCompatActivity {
// UI variables
    EditText etName, etAge, etPhone, etEmail,
            etPassword, etConfirmPassword;

    Spinner spGender;

    Button btnRegisterPatient, btnUploadImage, btnBackToLogin;

    ImageView imgProfile;

    FirebaseAuth mAuth;
    FirebaseFirestore db;
// onCreate() runs when the registration screen opens.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_register);// load xml layout

        //initialize  Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Views Connect Java variables to XML views
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        spGender = findViewById(R.id.spGender);

        btnRegisterPatient = findViewById(R.id.btnRegisterPatient);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        imgProfile = findViewById(R.id.imgProfile);

        // Gender spinner
        String[] genderList = {"Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                genderList
        );
        spGender.setAdapter(adapter);

        // IMAGE PICKER This part allows the patient to select an image
        ActivityResultLauncher<Intent> imagePicker =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result -> {
                            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                                Uri selectedImageUri = result.getData().getData();
                                imgProfile.setImageURI(selectedImageUri);
                                Toast.makeText(this,
                                        "Image selected for preview only",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

        btnUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePicker.launch(intent);
        });

        // Register button
        btnRegisterPatient.setOnClickListener(v -> registerPatient());// click button

        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(patient_register.this, login.class));
            finish();
        });
    }
// get information
    private void registerPatient() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String gender = spGender.getSelectedItem().toString();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();
// Validate part
        if (name.isEmpty()) {
            etName.setError("Enter your full name");
            etName.requestFocus();
            return;
        }
        if (age.isEmpty()) {
            etAge.setError("Enter your age");
            etAge.requestFocus();
            return;
        }
        try {
            if (Integer.parseInt(age) <= 0) {
                etAge.setError("Enter a valid age");
                etAge.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAge.setError("Enter a valid age");
            etAge.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Enter your phone number");
            etPhone.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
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
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
// Create Firebase Authentication account
        setSubmitting(true);// Disable registration button

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    FirebaseUser newUser = task.isSuccessful() && task.getResult() != null
                            ? task.getResult().getUser()
                            : null;
                    if (newUser != null) {
                        String uid = newUser.getUid();
                        String patientId = "PT" + System.currentTimeMillis();
// Create patient data
                        HashMap<String, Object> patient = new HashMap<>();
                        patient.put("uid", uid);
                        patient.put("name", name);
                        patient.put("age", age);
                        patient.put("gender", gender);
                        patient.put("phone", phone);
                        patient.put("email", email);
                        patient.put("patientId", patientId);
                        patient.put("role", "patient");
                        patient.put("createdAt", FieldValue.serverTimestamp());
// Save patient to Firestore
                        db.collection("users")
                                .document(uid)
                                .set(patient)
                                .addOnSuccessListener(unused -> {
                                    mAuth.signOut();
                                    Toast.makeText(this,
                                            "Patient registration successful. Please log in.",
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
                                            "Authentication account was created, but the patient profile could not be saved. "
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
                                "Patient registration failed: " + detail,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
// This controls the Register button
    private void setSubmitting(boolean submitting) {
        btnRegisterPatient.setEnabled(!submitting);
        btnRegisterPatient.setText(submitting ? "Registering..." : "Register Patient");
    }
// go to login page
    private void openLogin() {
        Intent intent = new Intent(this, login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
