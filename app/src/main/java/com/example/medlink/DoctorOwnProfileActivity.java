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
import java.util.Locale;
import java.util.Map;

/** Doctor-owned profile editor; uid and role are never editable. */
public class DoctorOwnProfileActivity extends AppCompatActivity {
    private FirebaseFirestore db; private String uid; private TextView state;
    private EditText name, phone, email, specialization, hospital, registration, address;
    @Override public void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_doctor_own_profile);findViewById(R.id.btnBackDoctorOwnProfile).setOnClickListener(v->finish());state=findViewById(R.id.txtDoctorOwnProfileState);name=findViewById(R.id.etDoctorOwnProfileName);phone=findViewById(R.id.etDoctorOwnProfilePhone);email=findViewById(R.id.etDoctorOwnProfileEmail);specialization=findViewById(R.id.etDoctorOwnProfileSpecialization);hospital=findViewById(R.id.etDoctorOwnProfileHospital);registration=findViewById(R.id.etDoctorOwnProfileRegistration);address=findViewById(R.id.etDoctorOwnProfileAddress);findViewById(R.id.btnSaveDoctorOwnProfile).setOnClickListener(v->save());db=FirebaseFirestore.getInstance();load();}
    private void load(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(u==null){SessionNavigator.openLogin(this);return;}uid=u.getUid();state.setText("Loading profile...");db.collection("users").document(uid).get().addOnSuccessListener(d->{String r=d.getString("role");if(!d.exists()||r==null||!"doctor".equals(r.trim().toLowerCase(Locale.ROOT))){SessionNavigator.signOutAndOpenLogin(this);return;}fill(name,d,"name");fill(phone,d,"phone");fill(email,d,"email");fill(specialization,d,"specialization");fill(hospital,d,"hospital");fill(registration,d,"registrationNo");fill(address,d,"address");state.setText("");}).addOnFailureListener(e->state.setText("Could not load profile. Check your connection and retry."));}
    private void save(){Map<String,Object> values=new HashMap<>();put(values,"name",name);put(values,"phone",phone);put(values,"email",email);put(values,"specialization",specialization);put(values,"hospital",hospital);put(values,"registrationNo",registration);put(values,"address",address);state.setText("Saving...");db.collection("users").document(uid).update(values).addOnSuccessListener(x->{state.setText("Profile saved.");Toast.makeText(this,"Profile saved.",Toast.LENGTH_SHORT).show();}).addOnFailureListener(e->state.setText("Could not save profile: "+e.getMessage()));}
    private void fill(EditText v,DocumentSnapshot d,String key){String x=d.getString(key);v.setText(x==null?"":x);}private void put(Map<String,Object>m,String key,EditText v){m.put(key,v.getText().toString().trim());}
}
