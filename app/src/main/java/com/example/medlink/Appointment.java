package com.example.medlink;

import com.google.firebase.Timestamp;
// is the model class. It defines the structure of an appointment and allows Firestore appointment documents to be converted into Java Appointment objects.
/** Firestore model for appointments/{appointmentId}. */
public class Appointment {
    private String appointmentId;// Unique ID of appointment
    private String patientUid;
    private String patientName;
    private String doctorUid;
    private String doctorName;
    private String date;
    private String time;
    private String reason;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
// empty constructor
    public Appointment() { }
// getters and setters - read and change the appointment data.
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    public String getPatientUid() { return patientUid; }
    public void setPatientUid(String patientUid) { this.patientUid = patientUid; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorUid() { return doctorUid; }
    public void setDoctorUid(String doctorUid) { this.doctorUid = doctorUid; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
