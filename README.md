# MEDLINK – Connected Healthcare Management System

<img width="792" height="447" alt="image" src="https://github.com/user-attachments/assets/e05dce34-1d89-4ecb-ad1b-a6b639ded6ed" />

![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84)
![Language: Java](https://img.shields.io/badge/Language-Java-E76F00)
![Backend: Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28)
![Status: Academic prototype](https://img.shields.io/badge/Status-Academic%20prototype-2563EB)

## Overview

MEDLINK is a university mobile application project that connects patients, doctors and pharmacies in a unified Android healthcare management platform. It aims to reduce fragmented communication and simplify appointment management, medical records, digital prescriptions and pharmacy interactions.
<img width="872" height="701" alt="image" src="https://github.com/user-attachments/assets/1ee41082-a0f4-4999-aabe-5c153e307dc1" />

## Features

| Patient | Doctor | Pharmacy |
| --- | --- | --- |
| Register and manage profiles | Register and manage patients | Manage pharmacy profile |
| Find doctors and book appointments | Review and manage appointments | Receive prescriptions from patients or doctors |
| View and upload medical reports | Review patient history and reports | Review prescription requests |
| View and share prescriptions | Create and share prescriptions | Create and upload pharmacy bills |

## Technology stack

- **Frontend:** Java, XML layouts, Android SDK, AndroidX, Material Components
- **Development:** Android Studio and Gradle
- **Authentication:** Firebase Authentication
- **Database:** Cloud Firestore
- **File uploads:** Cloudinary via HTTP

## Application architecture

```mermaid
flowchart TD
    A[MEDLINK Android application] --> B[Firebase Authentication]
    B --> P[Patient dashboard]
    B --> D[Doctor dashboard]
    B --> H[Pharmacy dashboard]
    P --> F[Cloud Firestore]
    D --> F
    H --> F
    P --> C[Cloudinary uploads]
    D --> C
    H --> C
```

See [architecture and data model](docs/ARCHITECTURE.md) for more details.

## Application screenshot

<img width="200" height="400" alt="7" src="https://github.com/user-attachments/assets/183faa50-85e5-4e86-8b52-b24f002b73c9" />
<img width="200" height="400" alt="6" src="https://github.com/user-attachments/assets/07df104e-c5af-4a6f-b28e-3cde6b3ba629" />
<img width="200" height="400" alt="24" src="https://github.com/user-attachments/assets/8e681906-6e3e-441b-ad04-b31c342d0283" />
<img width="200" height="400" alt="doctor-patient-registration" src="https://github.com/user-attachments/assets/40520882-1e8d-4109-91ff-a5c39502a9e9" />
<img width="200" height="400" alt="3" src="https://github.com/user-attachments/assets/d16711a2-4182-4032-9ad6-779d3e531040" />
<img width="200" height="400" alt="8" src="https://github.com/user-attachments/assets/d2d6ab6d-1460-4903-a7f4-a95ee06d39b5" />

<img src="screenshots/doctor-patient-registration.jpeg" alt="MEDLINK patient registration screen in the doctor module" width="260">

Additional screenshots should use fictional demo accounts and contain no personal or medical information.

## Repository structure

```text
MEDLINK-Healthcare-Management-System/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/medlink/
│           ├── res/
│           └── AndroidManifest.xml
├── docs/
│   ├── ARCHITECTURE.md
│   ├── SETUP.md
│   └── PUBLICATION_CHECKLIST.md
├── screenshots/
│   └── doctor-patient-registration.jpeg
├── .gitignore
└── README.md
```

## Setup and installation

This repository is an organized source export, not a complete buildable Android Studio project yet. The original Gradle configuration, Gradle wrapper, Firebase configuration and Firestore security rules were not supplied.

Restore the missing files from your original Android Studio project, then configure an isolated Firebase demonstration project and Cloudinary test account. See the [setup guide](docs/SETUP.md).

## Skills demonstrated

- Android development and object-oriented programming in Java
- XML layouts and mobile UI/UX design
- Role-based application workflows
- Firebase Authentication and Firestore integration
- HTTP file upload integration
- Application architecture and data modeling

## Roadmap

- Appointment and prescription notifications
- Doctor availability and time-slot scheduling
- Doctor–patient messaging
- Secure document access and storage
- Improved access-control testing and validation

## Project status

Academic prototype. The supplied source implements core workflows; the organized export has not been compiled or tested end to end.

**Disclaimer:** This project is for educational purposes only. Do not use it for clinical care or real patient data. Authentication, authorization, secure file storage and data protection must be independently verified before any real-world use.

## License

No open-source license has been assigned to this source export. Confirm project ownership and collaborator permissions before selecting a license.
