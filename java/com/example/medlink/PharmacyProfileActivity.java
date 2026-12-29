package com.example.medlink;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

/** Pharmacy-owned private profile editor with a synchronized safe directory record. */
public class PharmacyProfileActivity extends AppCompatActivity {
    private FirebaseFirestore db; private String uid; private TextView state;
    private EditText name, owner, phone, email, address, license, hours, about;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_pharmacy_profile);
        findViewById(R.id.btnBackPharmacyProfile).setOnClickListener(v -> finish());
        state=findViewById(R.id.txtPharmacyProfileState);name=findViewById(R.id.etPharmacyProfileName);owner=findViewById(R.id.etPharmacyProfileOwner);phone=findViewById(R.id.etPharmacyProfilePhone);email=findViewById(R.id.etPharmacyProfileEmail);address=findViewById(R.id.etPharmacyProfileAddress);license=findViewById(R.id.etPharmacyProfileLicense);hours=findViewById(R.id.etPharmacyProfileHours);about=findViewById(R.id.etPharmacyProfileAbout);
        findViewById(R.id.btnSavePharmacyProfile).setOnClickListener(v -> save()); db=FirebaseFirestore.getInstance();load();
    }
    private void load(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(u==null){SessionNavigator.openLogin(this);return;}uid=u.getUid();state.setText("Loading profile...");db.collection("users").document(uid).get().addOnSuccessListener(d->{if(!d.exists()||!"pharmacy".equals(d.getString("role"))){SessionNavigator.signOutAndOpenLogin(this);return;}fill(name,d,"pharmacyName");fill(owner,d,"owner");fill(phone,d,"phone");fill(email,d,"email");fill(address,d,"address");fill(license,d,"licenseNo");fill(hours,d,"openingHours");fill(about,d,"about");state.setText("");}).addOnFailureListener(e->state.setText("Could not load profile. Check your connection and retry."));}
    private void save(){Map<String,Object> profile=new HashMap<>();put(profile,"pharmacyName",name);put(profile,"owner",owner);put(profile,"phone",phone);put(profile,"email",email);put(profile,"address",address);put(profile,"licenseNo",license);put(profile,"openingHours",hours);put(profile,"about",about);state.setText("Saving...");db.collection("users").document(uid).update(profile).addOnSuccessListener(x->syncDirectory()).addOnFailureListener(e->state.setText("Could not save profile: "+e.getMessage()));}
    private void syncDirectory(){Map<String,Object> directory=new HashMap<>();directory.put("pharmacyUid",uid);directory.put("name",name.getText().toString().trim());directory.put("phone",phone.getText().toString().trim());directory.put("address",address.getText().toString().trim());directory.put("license",license.getText().toString().trim());directory.put("updatedAt", FieldValue.serverTimestamp());db.collection("pharmacies").document(uid).set(directory).addOnSuccessListener(x->state.setText("Profile saved.")).addOnFailureListener(e->state.setText("Private profile saved; pharmacy directory sync failed."));}
    private void fill(EditText view,DocumentSnapshot d,String key){String value=d.getString(key);view.setText(value==null?"":value);}private void put(Map<String,Object> map,String key,EditText view){map.put(key,view.getText().toString().trim());}
}
