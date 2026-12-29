package com.example.medlink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class register_selection extends AppCompatActivity {

    Button btnDoctor, btnPatient, btnPharmacy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_selection);

        btnDoctor = findViewById(R.id.btnDoctor);
        btnPatient = findViewById(R.id.btnPatient);
        btnPharmacy = findViewById(R.id.btnPharmacy);

        btnDoctor.setOnClickListener(v -> {

            startActivity(new Intent(
                    register_selection.this,
                    doctor_register.class));

        });

        btnPatient.setOnClickListener(v -> {

            startActivity(new Intent(
                    register_selection.this,
                    patient_register.class));

        });

        btnPharmacy.setOnClickListener(v -> {

            startActivity(new Intent(
                    register_selection.this,
                    pharmacy_register.class));

        });

    }
}