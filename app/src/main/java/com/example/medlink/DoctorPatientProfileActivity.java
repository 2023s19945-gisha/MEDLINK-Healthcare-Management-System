package com.example.medlink;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** All data here is gated by patientDoctorLinks/{patientUid}_{doctorUid}. */
public class DoctorPatientProfileActivity extends AppCompatActivity {
    public static final String EXTRA_PATIENT_UID="patientUid";
    private String patientUid, doctorUid, patientName="Patient", doctorName="Doctor";
    private FirebaseFirestore db; private TextView details,state; private LinearLayout history;
    private EditText nameInput,phoneInput,diagnosis,medicines,instructions; private Button update,create;
    @Override public void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_doctor_patient_profile);patientUid=getIntent().getStringExtra(EXTRA_PATIENT_UID);db=FirebaseFirestore.getInstance();details=findViewById(R.id.txtDoctorPatientDetails);state=findViewById(R.id.txtDoctorPatientState);history=findViewById(R.id.doctorPatientHistory);nameInput=findViewById(R.id.etDoctorPatientName);phoneInput=findViewById(R.id.etDoctorPatientPhone);diagnosis=findViewById(R.id.etDiagnosis);medicines=findViewById(R.id.etMedicines);instructions=findViewById(R.id.etInstructions);update=findViewById(R.id.btnUpdatePatient);create=findViewById(R.id.btnCreatePatientPrescription);findViewById(R.id.btnBackFromDoctorPatient).setOnClickListener(v->finish());update.setOnClickListener(v->updatePatient());create.setOnClickListener(v->createPrescription());verify();}
    private void verify(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(u==null){SessionNavigator.openLogin(this);return;}doctorUid=u.getUid();if(patientUid==null||patientUid.trim().isEmpty()){error("No patient selected.");return;}state.setText("Loading patient history...");db.collection("users").document(doctorUid).get().addOnSuccessListener(d->{String r=d.getString("role");if(!d.exists()||r==null||!"doctor".equals(r.trim().toLowerCase(Locale.ROOT))){SessionNavigator.signOutAndOpenLogin(this);return;}doctorName=text(d.getString("name"),"Doctor");db.collection("patientDoctorLinks").document(patientUid+"_"+doctorUid).get().addOnSuccessListener(link->{if(!link.exists()){error("You are not authorized to view this patient.");return;}loadPatient();}).addOnFailureListener(e->error("Could not verify authorization."));}).addOnFailureListener(e->error("Could not verify doctor profile."));}
    private void loadPatient(){db.collection("users").document(patientUid).get().addOnSuccessListener(p->{String r=p.getString("role");if(!p.exists()||r==null||!"patient".equals(r.trim().toLowerCase(Locale.ROOT))){error("Patient profile unavailable.");return;}patientName=text(p.getString("name"),"Patient");nameInput.setText(patientName);phoneInput.setText(text(p.getString("phone"),""));details.setText("Patient: "+patientName+"\nPatient ID: "+text(p.getString("patientId"),"Not provided")+"\nPhone: "+text(p.getString("phone"),"Not provided")+"\nEmail: "+text(p.getString("email"),"Not provided"));loadHistory();}).addOnFailureListener(e->error("Could not load patient details."));}
    private void loadHistory(){history.removeAllViews();state.setText("Loading medical history...");loadAppointments();loadReports();loadPrescriptions();}
    private void loadAppointments(){db.collection("appointments").whereEqualTo("doctorUid",doctorUid).get().addOnSuccessListener(q->{for(QueryDocumentSnapshot d:q)if(patientUid.equals(d.getString("patientUid")))row("Appointment",d.getString("date")+" "+d.getString("time")+" — "+d.getString("status")+"\n"+text(d.getString("reason"),""));}).addOnFailureListener(e->row("Appointments","Could not load appointments."));}
    private void loadReports(){db.collection("reports").whereEqualTo("patientUid",patientUid).get().addOnSuccessListener(q->{for(QueryDocumentSnapshot d:q)row("Medical report",text(d.getString("fileName"),"Report")+" — "+text(d.getString("reportType"),"medical"));}).addOnFailureListener(e->row("Medical reports","No accessible reports."));}
    private void loadPrescriptions(){db.collection("prescriptions").whereEqualTo("doctorUid",doctorUid).get().addOnSuccessListener(q->{for(QueryDocumentSnapshot d:q)if(patientUid.equals(d.getString("patientUid")))row("Prescription",text(d.getString("diagnosis"),"Diagnosis not provided")+"\n"+text(d.getString("medicines"),""));state.setText("Medical history loaded.");}).addOnFailureListener(e->row("Prescriptions","Could not load prescriptions."));}
    private void row(String heading,String body){TextView v=new TextView(this);v.setText(heading+"\n"+body);v.setPadding(12,14,12,14);history.addView(v);}
    private void updatePatient(){String n=nameInput.getText().toString().trim(),p=phoneInput.getText().toString().trim();if(n.isEmpty()){nameInput.setError("Name is required");return;}Map<String,Object>m=new HashMap<>();m.put("name",n);m.put("phone",p);update.setEnabled(false);db.collection("users").document(patientUid).update(m).addOnSuccessListener(x->{update.setEnabled(true);Toast.makeText(this,"Patient details updated.",Toast.LENGTH_SHORT).show();loadPatient();}).addOnFailureListener(e->{update.setEnabled(true);error("Update failed: "+e.getMessage());});}
    private void createPrescription(){String d=diagnosis.getText().toString().trim(),m=medicines.getText().toString().trim(),i=instructions.getText().toString().trim();if(d.isEmpty()||m.isEmpty()||i.isEmpty()){if(d.isEmpty())diagnosis.setError("Required");if(m.isEmpty())medicines.setError("Required");if(i.isEmpty())instructions.setError("Required");return;}String id=db.collection("prescriptions").document().getId();Map<String,Object>p=new HashMap<>();p.put("prescriptionId",id);p.put("patientUid",patientUid);p.put("patientName",patientName);p.put("doctorUid",doctorUid);p.put("doctorName",doctorName);p.put("appointmentId","");p.put("diagnosis",d);p.put("medicines",m);p.put("instructions",i);p.put("notes","");p.put("createdAt",FieldValue.serverTimestamp());p.put("updatedAt",FieldValue.serverTimestamp());create.setEnabled(false);db.collection("prescriptions").document(id).set(p).addOnSuccessListener(x->{create.setEnabled(true);diagnosis.setText("");medicines.setText("");instructions.setText("");Toast.makeText(this,"Prescription created.",Toast.LENGTH_LONG).show();loadHistory();}).addOnFailureListener(e->{create.setEnabled(true);error("Prescription failed: "+e.getMessage());});}
    private String text(String v,String f){return v==null||v.trim().isEmpty()?f:v;}private void error(String m){state.setText(m);Toast.makeText(this,m,Toast.LENGTH_LONG).show();}
}
