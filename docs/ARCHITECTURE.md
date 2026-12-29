# Architecture and data model

The application uses role-specific Android activities and XML layouts. Users authenticate with Firebase Authentication; activity classes use Firestore to read and write workflow records. CloudinaryUploader handles direct HTTP multipart file uploads. The Java package is `com.example.medlink`.

## Representative source files

| Area | Source files |
| --- | --- |
| Sign-in and navigation | login.java, register_selection.java, SessionNavigator.java |
| Patient | PatientDash.java, BookAppointmentActivity.java, PatientProfileActivity.java, PatientPrescriptionDetailActivity.java |
| Doctor | DoctorDash.java, DoctorAppointmentsActivity.java, DoctorPatientProfileActivity.java, DoctorPrescriptionsActivity.java |
| Pharmacy | PharmacyDash.java, PharmacyRequestsActivity.java, PharmacyBillActivity.java |
| Models | Appointment.java, Prescription.java, Report.java, Bill.java, PatientDoctorLink.java, PharmacyRequest.java, user.java |
| Upload integration | CloudinaryUploader.java |

## Firestore collection names observed in the source

| Collection | Intended responsibility |
| --- | --- |
| users | Account and profile records |
| pharmacies | Pharmacy directory records |
| appointments | Appointment workflow |
| patientDoctorLinks | Links between doctors and patients |
| patientRegistrationRequests | Patient registration requests |
| reports | Report metadata |
| prescriptions | Prescription records |
| pharmacyRequests | Prescription requests to pharmacies |
| bills | Pharmacy bill records |

This is a structural overview, not a verified database schema or security audit. The original database rules and indexes are not included.
