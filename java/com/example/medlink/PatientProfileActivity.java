package com.example.medlink;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

/** Patient-owned profile editor. It never changes uid, role, or authentication identity. */
public class PatientProfileActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private String uid;
    private TextView state;
    private EditText name, phone, email, dob, gender, blood, address, emergencyName, emergencyPhone, allergies, conditions, medications;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile);
        findViewById(R.id.btnBackPatientProfile).setOnClickListener(v -> finish());
        state = findViewById(R.id.txtPatientProfileState);
        name=findViewById(R.id.etPatientProfileName); phone=findViewById(R.id.etPatientProfilePhone); email=findViewById(R.id.etPatientProfileEmail);
        dob=findViewById(R.id.etPatientProfileDob); gender=findViewById(R.id.etPatientProfileGender); blood=findViewById(R.id.etPatientProfileBlood);
        address=findViewById(R.id.etPatientProfileAddress); emergencyName=findViewById(R.id.etPatientProfileEmergencyName); emergencyPhone=findViewById(R.id.etPatientProfileEmergencyPhone);
        allergies=findViewById(R.id.etPatientProfileAllergies); conditions=findViewById(R.id.etPatientProfileConditions); medications=findViewById(R.id.etPatientProfileMedications);
        findViewById(R.id.btnSavePatientProfile).setOnClickListener(v -> save());
        db=FirebaseFirestore.getInstance(); load();
    }
    private void load() {
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        if(user==null){SessionNavigator.openLogin(this);return;} uid=user.getUid(); state.setText("Loading profile...");
        db.collection("users").document(uid).get().addOnSuccessListener(d -> {
            if(!d.exists() || !"patient".equals(d.getString("role"))){SessionNavigator.signOutAndOpenLogin(this);return;}
            fill(name,d,"name");fill(phone,d,"phone");fill(email,d,"email");fill(dob,d,"dateOfBirth");fill(gender,d,"gender");fill(blood,d,"bloodGroup");fill(address,d,"address");fill(emergencyName,d,"emergencyContactName");fill(emergencyPhone,d,"emergencyContactPhone");fill(allergies,d,"allergies");fill(conditions,d,"medicalConditions");fill(medications,d,"currentMedications");state.setText("");
        }).addOnFailureListener(e -> state.setText("Could not load profile. Check your connection and retry."));
    }
    private void save() {
        Map<String,Object> values=new HashMap<>();
        put(values,"name",name);put(values,"phone",phone);put(values,"email",email);put(values,"dateOfBirth",dob);put(values,"gender",gender);put(values,"bloodGroup",blood);put(values,"address",address);put(values,"emergencyContactName",emergencyName);put(values,"emergencyContactPhone",emergencyPhone);put(values,"allergies",allergies);put(values,"medicalConditions",conditions);put(values,"currentMedications",medications);
        state.setText("Saving...");
        db.collection("users").document(uid).update(values).addOnSuccessListener(x -> {state.setText("Profile saved.");Toast.makeText(this,"Profile saved.",Toast.LENGTH_SHORT).show();}).addOnFailureListener(e -> state.setText("Could not save profile: "+e.getMessage()));
    }
    private void fill(EditText view, DocumentSnapshot d, String key){String value=d.getString(key);view.setText(value==null?"":value);}
    private void put(Map<String,Object> map,String key,EditText view){map.put(key,view.getText().toString().trim());}
}
