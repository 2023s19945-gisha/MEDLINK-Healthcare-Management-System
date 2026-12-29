package com.example.medlink;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Shared, protected basic data screen for the approved foundation features. */
public class DataFeatureActivity extends AppCompatActivity {
    public static final String EXTRA_MODE = "mode";
    private String mode, uid, role;
    private FirebaseFirestore db;
    private TextView title, state;
    private LinearLayout results;
    private EditText first, second, third;
    private Button action;

    // File picker used for reports and pharmacy bills
    private final ActivityResultLauncher<String> filePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::uploadSelectedFile);

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_data_feature);

        // Get selected feature mode and initialize Firestore
        mode = getIntent().getStringExtra(EXTRA_MODE); db = FirebaseFirestore.getInstance();

        // Connect layout components
        title=findViewById(R.id.txtFeatureTitle); state=findViewById(R.id.txtFeatureState); results=findViewById(R.id.featureResults);
        first=findViewById(R.id.etFeatureFirst); second=findViewById(R.id.etFeatureSecond); third=findViewById(R.id.etFeatureThird); action=findViewById(R.id.btnFeatureAction);

        // Configure buttons and verify the logged-in user's role
        findViewById(R.id.btnFeatureBack).setOnClickListener(v -> finish()); action.setOnClickListener(v -> performAction()); verify();
    }

    private void verify() {
        // Get the currently logged-in Firebase user
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser(); if(user==null){SessionNavigator.openLogin(this);return;} uid=user.getUid();

        // Check the user's role before allowing access
        db.collection("users").document(uid).get().addOnSuccessListener(p->{ role=p.getString("role"); if(!p.exists()||role==null||!allowed(role.trim().toLowerCase(Locale.ROOT))){SessionNavigator.signOutAndOpenLogin(this);return;} configure(); load(); }).addOnFailureListener(e->error("Could not verify your profile."));
    }

    // Check whether the selected mode is allowed for the user's role
    private boolean allowed(String r){ return mode!=null && ((mode.startsWith("patient_")&&"patient".equals(r))||(mode.startsWith("doctor_")&&"doctor".equals(r))||(mode.startsWith("pharmacy_")&&"pharmacy".equals(r))); }

    private void configure(){
        // Set screen title from the selected mode
        String label=mode.replace('_',' '); title.setText(label.substring(0,1).toUpperCase(Locale.ROOT)+label.substring(1));

        // Hide all input fields and action button by default
        first.setVisibility(View.GONE);second.setVisibility(View.GONE);third.setVisibility(View.GONE);action.setVisibility(View.GONE);

        // Configure patient report upload
        if("patient_reports".equals(mode)){action.setText("Upload Report");action.setVisibility(View.VISIBLE);}

        // Configure doctor patient registration request
        if("doctor_register".equals(mode)){ first.setHint("Patient name");second.setHint("Email or phone");third.setHint("Date of birth, gender, address");showInputs("Create Registration Request"); }

        // Configure doctor prescription creation
        if("doctor_prescriptions".equals(mode)){ first.setHint("Authorized patient UID");second.setHint("Medicines and instructions");third.setHint("Notes (optional)");showInputs("Create Prescription"); }

        // Configure patient pharmacy request
        if("patient_pharmacy".equals(mode)){ first.setHint("Prescription ID");second.setHint("Pharmacy UID");showInputs("Send Prescription"); }

        // Configure pharmacy bill upload
        if("pharmacy_bills".equals(mode)){ first.setHint("Prescription ID");second.setHint("Patient UID");third.setHint("Doctor UID");showInputs("Choose Bill File"); }
    }

    // Display the required input fields and action button
    private void showInputs(String text){first.setVisibility(View.VISIBLE);second.setVisibility(View.VISIBLE);third.setVisibility(View.VISIBLE);action.setText(text);action.setVisibility(View.VISIBLE);}

    private void load(){ state.setText("Loading...");results.removeAllViews();

        // Load the doctor's profile directly from users collection
        if ("doctor_profile".equals(mode)) {
            db.collection("users").document(uid).get().addOnSuccessListener(d -> {
                state.setText(d.exists() ? d.getData().toString() : "Profile not found.");
            }).addOnFailureListener(e -> error("Could not load profile."));
            return;
        }

        // Load the patient's complete medical history
        if ("patient_history".equals(mode)) { loadPatientHistory(); return; }

        String collection; String field;

        // Select Firestore collection and search field for each feature
        switch(mode){
            case "patient_reports": collection="reports";field="patientUid";break;
            case "patient_prescriptions": collection="prescriptions";field="patientUid";break;
            case "patient_bills": collection="bills";field="patientUid";break;
            case "patient_pharmacy": collection="users";field="role";break;
            case "doctor_patients": collection="patientDoctorLinks";field="doctorUid";break;
            case "doctor_prescriptions": collection="prescriptions";field="doctorUid";break;
            case "doctor_bills": collection="bills";field="doctorUid";break;
            case "pharmacy_doctor_requests": collection="pharmacyRequests";field="pharmacyUid";break;
            case "pharmacy_patient_requests": collection="pharmacyRequests";field="pharmacyUid";break;
            case "pharmacy_bills": collection="bills";field="pharmacyUid";break;
            default: state.setText("No records yet.");return;
        }

        // Query Firestore for records belonging to the current feature/user
        db.collection(collection).whereEqualTo(field, "patient_pharmacy".equals(mode)?"pharmacy":uid).get().addOnSuccessListener(q->{
            int count=0;

            // Process each returned Firestore record
            for(QueryDocumentSnapshot d:q){
                // Filter pharmacy requests by who sent the request
                if(("pharmacy_doctor_requests".equals(mode)&&!"doctor".equals(d.getString("senderType")))||("pharmacy_patient_requests".equals(mode)&&!"patient".equals(d.getString("senderType"))))continue;

                // Add the record to the screen
                addRow(formatRecord(collection,d), d.getString("cloudinaryUrl"), "patient_prescriptions".equals(mode)?d.getId():null);count++;
            }
            state.setText(count==0?"No records yet.":"");
        }).addOnFailureListener(e->error("Could not load records. Check your connection and Firestore rules."));
    }

    // Load records from all medical history collections
    private void loadPatientHistory(){String[] collections={"appointments","reports","prescriptions","pharmacyRequests","bills"};for(String c:collections)db.collection(c).whereEqualTo("patientUid",uid).get().addOnSuccessListener(q->{for(QueryDocumentSnapshot d:q)addRow(formatRecord(c,d),d.getString("cloudinaryUrl"),"prescriptions".equals(c)?d.getId():null);if(results.getChildCount()==0)state.setText("No medical history yet.");else state.setText("");}).addOnFailureListener(e->error("Could not load medical history."));}

    // Create and display a clickable record row
    private void addRow(String text,String cloudinaryUrl,String prescriptionId){TextView row=new TextView(this);row.setText(text);row.setTextColor(getColor(R.color.medlink_text));row.setTextSize(15);row.setLineSpacing(3,1f);row.setBackgroundResource(R.drawable.rounded_card);row.setPadding(18,18,18,18);LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);params.setMargins(0,8,0,8);row.setLayoutParams(params);

        // Open Cloudinary file when a file URL exists
        if(cloudinaryUrl!=null&&!cloudinaryUrl.trim().isEmpty())row.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(cloudinaryUrl))));

            // Open prescription details when the row represents a prescription
        else if(prescriptionId!=null){row.setOnClickListener(v->{Intent i=new Intent(this,PatientPrescriptionDetailActivity.class);i.putExtra(PatientPrescriptionDetailActivity.EXTRA_PRESCRIPTION_ID,prescriptionId);startActivity(i);});}

        results.addView(row);
    }

    // Format Firestore records into readable text
    private String formatRecord(String collection, QueryDocumentSnapshot d){
        if("appointments".equals(collection))return "Appointment\nDoctor: "+value(d.getString("doctorName"))+"\nDate: "+value(d.getString("date"))+" "+value(d.getString("time"))+"\nReason: "+value(d.getString("reason"))+"\nStatus: "+value(d.getString("status"));
        if("reports".equals(collection))return "Report\nFile: "+value(d.getString("fileName"))+"\nType: "+value(d.getString("fileType"))+"\nUploaded: "+date(d.getTimestamp("createdAt"))+"\nTap to open";
        if("prescriptions".equals(collection))return "Prescription\nDoctor: "+value(d.getString("doctorName"))+"\nDiagnosis: "+value(d.getString("diagnosis"))+"\nMedicines: "+value(d.getString("medicines"))+"\nCreated: "+date(d.getTimestamp("createdAt"))+"\nTap to view";
        if("pharmacyRequests".equals(collection))return "Pharmacy Request\nPatient: "+value(d.getString("patientName"))+"\nDoctor: "+value(d.getString("doctorName"))+"\nSent by: "+value(d.getString("senderType"))+"\nStatus: "+value(d.getString("status"))+"\nDate: "+date(d.getTimestamp("createdAt"));
        if("bills".equals(collection))return "Pharmacy Bill\nPharmacy: "+value(d.getString("pharmacyName"))+"\nDoctor: "+value(d.getString("doctorName"))+"\nAmount: "+value(d.get("amount"))+"\nStatus: "+value(d.getString("status"))+"\nDate: "+date(d.getTimestamp("createdAt"))+(d.getString("cloudinaryUrl")==null?"":"\nTap to open bill");
        return "Record";
    }

    // Return a default message when a field is missing
    private String value(Object v){return v==null||String.valueOf(v).trim().isEmpty()?"Not provided":String.valueOf(v);}

    // Convert Firestore timestamp into readable date/time
    private String date(Timestamp t){return t==null?"Not provided":java.text.DateFormat.getDateTimeInstance().format(t.toDate());}

    private void performAction(){
        // Open file picker for patient medical reports
        if("patient_reports".equals(mode)){filePicker.launch("*/*");return;}

        // Open file picker for pharmacy bills
        if("pharmacy_bills".equals(mode)){filePicker.launch("*/*");return;}

        // Create doctor registration request
        if("doctor_register".equals(mode)){createRegistrationRequest();return;}

        // Create doctor prescription
        if("doctor_prescriptions".equals(mode)){createPrescription();return;}

        // Send prescription to pharmacy
        if("patient_pharmacy".equals(mode)){createPharmacyRequest();}
    }

    // Create a new patient registration request in Firestore
    private void createRegistrationRequest(){ if(first.getText().toString().trim().isEmpty()){first.setError("Required");return;} DocumentReference ref=db.collection("patientRegistrationRequests").document(); Map<String,Object> m=new HashMap<>();m.put("requestId",ref.getId());m.put("doctorUid",uid);m.put("patientName",first.getText().toString().trim());m.put("contact",second.getText().toString().trim());m.put("details",third.getText().toString().trim());m.put("status","pendingActivation");m.put("createdAt",FieldValue.serverTimestamp());ref.set(m).addOnSuccessListener(x->success("Registration request created. The patient must activate an account separately.")); }

    // Create a prescription record for a patient
    private void createPrescription(){ if(first.getText().toString().trim().isEmpty()||second.getText().toString().trim().isEmpty()){first.setError("Patient UID required");second.setError("Medicines required");return;} DocumentReference ref=db.collection("prescriptions").document();Map<String,Object>m=new HashMap<>();m.put("prescriptionId",ref.getId());m.put("patientUid",first.getText().toString().trim());m.put("doctorUid",uid);m.put("medicines",second.getText().toString().trim());m.put("instructions",second.getText().toString().trim());m.put("notes",third.getText().toString().trim());m.put("createdAt",FieldValue.serverTimestamp());m.put("updatedAt",FieldValue.serverTimestamp());ref.set(m).addOnSuccessListener(x->success("Prescription created.")); }

    // Create a request to send a prescription to a pharmacy
    private void createPharmacyRequest(){if(first.getText().toString().trim().isEmpty()||second.getText().toString().trim().isEmpty()){first.setError("Prescription ID required");second.setError("Pharmacy UID required");return;}DocumentReference ref=db.collection("pharmacyRequests").document();Map<String,Object>m=new HashMap<>();m.put("requestId",ref.getId());m.put("pharmacyUid",second.getText().toString().trim());m.put("prescriptionId",first.getText().toString().trim());m.put("patientUid",uid);m.put("doctorUid","");m.put("senderType","patient");m.put("status","pending");m.put("createdAt",FieldValue.serverTimestamp());ref.set(m).addOnSuccessListener(x->success("Prescription request sent."));}

    // Upload report/bill to Cloudinary and save its metadata in Firestore
    private void uploadSelectedFile(Uri uri){if(uri==null)return;boolean report="patient_reports".equals(mode);String collection=report?"reports":"bills";String id=db.collection(collection).document().getId();String folder=(report?"reports/"+uid+"/"+id:"bills/"+uid+"/"+id);state.setText("Uploading file...");

        // Upload the selected file using CloudinaryUploader
        CloudinaryUploader.upload(this,uri,folder,new CloudinaryUploader.Callback(){
            public void onSuccess(String url,String publicId,String fileName,String fileType,long size){
                // Return to the UI thread before updating Firestore/UI
                runOnUiThread(()->{
                    Map<String,Object>m=new HashMap<>();

                    // Store uploaded file information
                    m.put(report?"reportId":"billId",id);m.put("fileName",fileName);m.put("fileType",fileType);m.put("fileSize",size);
                    m.put("cloudinaryUrl",url);m.put("cloudinaryPublicId",publicId);m.put("cloudinaryFolder",folder);
                    m.put("createdAt",FieldValue.serverTimestamp());m.put("updatedAt",FieldValue.serverTimestamp());

                    // Store report-specific information
                    if(report){m.put("patientUid",uid);m.put("reportType","medical");}

                    // Store bill-specific information
                    else{m.put("pharmacyUid",uid);m.put("prescriptionId",first.getText().toString().trim());m.put("patientUid",second.getText().toString().trim());m.put("doctorUid",third.getText().toString().trim());m.put("status","pending");}

                    // Save file metadata in the correct Firestore collection
                    db.collection(collection).document(id).set(m).addOnSuccessListener(x->success("File uploaded." )).addOnFailureListener(e->error("Could not save file metadata: "+e.getMessage()));
                });
            }

            // Show upload error on the UI thread
            public void onError(String message){runOnUiThread(()->error(message));}
        });
    }

    // Show success message and reload records
    private void success(String m){Toast.makeText(this,m,Toast.LENGTH_LONG).show();load();}

    // Show error message to the user
    private void error(String m){state.setText(m);Toast.makeText(this,m,Toast.LENGTH_LONG).show();}
}

