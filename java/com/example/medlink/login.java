package com.example.medlink;

import android.content.Intent;// Used to move from one Activity to another
import android.os.Bundle;
import android.util.Patterns;// Used to check whether the email looks like a valid email address.
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;//Login/authentication
import com.google.firebase.auth.FirebaseUser;// Represents the currently logged-in user
import com.google.firebase.firestore.FirebaseFirestore;// Connects to Firestore database

import java.util.Locale;

public class login extends AppCompatActivity {
// Variables
    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private FirebaseAuth mAuth;//handle sign in and out
    private FirebaseFirestore db;// communicate with database
    private boolean retryProfileLoad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);// load xml layout
// Connect to Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
// Connect Java to the XML controls
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
// login firebase click button
        btnLogin.setOnClickListener(v -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();// chech User is already logged in
            if (retryProfileLoad && currentUser != null) {  //  still log go to dashbord
                redirectToDashboard(currentUser.getUid());
            } else {
                loginUser();// else log
            }
        });
        btnRegister.setOnClickListener(v ->// REGISTER button
                startActivity(new Intent(login.this, register_selection.class)));

        FirebaseUser currentUser = mAuth.getCurrentUser();// Is there already a logged-in user
        if (currentUser != null) {// login befor load dashbord with check uid
            redirectToDashboard(currentUser.getUid());
        }
    }

    private void redirectToDashboard(String uid) {// method receives the Firebase user's UID.
        if (uid == null || uid.trim().isEmpty()) {// Check UID missing or empty
            showSignedOutProfileError("Your account session is invalid. Please log in again.");
            return;
        }

        setLoading(true, "Loading profile...");
        // Firestore "query
        db.collection("users") // Find the user whose UID is ABC123 and give me their data
                .document(uid)
                .get()// Read this document from Firestore
                .addOnSuccessListener(documentSnapshot -> {// Firestore successfully gives the data, this code runs
                    if (!documentSnapshot.exists()) {
                        showSignedOutProfileError("Your user profile was not found. Please register again.");
                        return;
                    }
// Get the user's role
                    String roleValue = documentSnapshot.getString("role");
                    if (roleValue == null) {
                        showSignedOutProfileError("Your user role is missing. Please contact support.");
                        return;
                    }
// Clean the role
                    String role = roleValue.trim().toLowerCase(Locale.ROOT);
                    Intent intent;
                    switch (role) {// Decide which dashboard to open
                        case "patient":
                            intent = new Intent(this, PatientDash.class);
                            break;
                        case "doctor":
                            intent = new Intent(this, DoctorDash.class);
                            break;
                        case "pharmacy":
                            intent = new Intent(this, PharmacyDash.class);
                            break;
                        default:
                            showSignedOutProfileError("Your user role is invalid. Please contact support.");
                            return;
                    }

                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);// actually opens
                    finish();
                })
                .addOnFailureListener(e -> showProfileLoadError(e));// if Firestore fails
    }
// actual login
    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {// Validate email
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        // Validate password
        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }
// Check whether this email and password belong to a registered Firebase account
        retryProfileLoad = false;
        setLoading(true, "Signing in...");
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();// Get Firebase user
                    if (user == null) {
                        showLoginError("Authentication succeeded but no user session was returned.");
                        return;
                    }
                    String uid = user.getUid();
                    redirectToDashboard(uid);
                })
                .addOnFailureListener(e -> showLoginError(
                        "Login failed: " + safeErrorMessage(e, "Please check your email and password.")));
    }

    private void showProfileLoadError(Exception error) {
        retryProfileLoad = true;
        setLoading(false, "Retry profile");
        Toast.makeText(this,
                "Could not load your profile. Check your connection and retry. "
                        + safeErrorMessage(error, ""),
                Toast.LENGTH_LONG).show();
    }

    private void showSignedOutProfileError(String message) {
        mAuth.signOut();
        retryProfileLoad = false;
        etEmail.setEnabled(true);
        etPassword.setEnabled(true);
        btnRegister.setEnabled(true);
        btnLogin.setEnabled(true);
        btnLogin.setText("LOGIN");
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showLoginError(String message) {
        retryProfileLoad = false;
        setLoading(false, "LOGIN");
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading, String buttonText) {
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
        btnLogin.setText(buttonText);
    }

    private String safeErrorMessage(Exception error, String fallback) {
        if (error != null && error.getMessage() != null && !error.getMessage().trim().isEmpty()) {
            return error.getMessage();
        }
        return fallback;
    }
}
