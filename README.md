# SwiftCare - Hospital Queue Management System

SwiftCare is a **JavaFX-based hospital queue management web application** designed to reduce patient waiting times and streamline hospital operations.  
It enables patients to book appointments, view their place in the queue in real-time, and access prescribed medicines, while hospitals can efficiently manage and reschedule appointments.

---

## 📌 Features

### For Patients
- Book appointments online.
- View current **queue position** in real time.
- Access prescribed medicines from the system.
- Receive updates and changes instantly.

### For Hospitals
- Manage and reschedule patient appointments.
- Monitor real-time patient queues.
- Support for limited seating capacity environments.
- Store and manage patient data securely.

---

## 🛠️ Tech Stack

- **Language:** Java  
- **Framework:** JavaFX (Interactive UI)  
- **Backend Services:** Firebase  
- **Database:** Firebase Firestore (Cloud Firestore)  
- **Authentication:** Firebase Authentication  
- **Real-time Sync:** Cloud Firestore real-time updates  

---

## 📂 Project Structure
SwiftCare/
├── src/ # Source code
├── .vscode/ # Editor settings
├── pom.xml # Maven project configuration
├── target/ # Compiled files
└── README.md # Project documentation

markdown

---

## 🚀 Installation & Setup

### Prerequisites
- **Java JDK 8+** installed.
- **Maven** installed.
- Internet connection (for Firebase).
- Firebase project setup with **Firestore** and **Authentication** enabled.

### Steps
1. **Clone the Repository**
   ```bash
   git clone https://github.com/pashu26-7/SwiftCare.git
   cd SwiftCare
Configure Firebase

Create a Firebase project.

Enable Cloud Firestore and Firebase Authentication.

Download google-services.json or Firebase config file and place it in the appropriate resource folder.

Build the Project

mvn clean install
Run the Application
mvn exec:java


🎯 Purpose
The system aims to:

Reduce patient wait times.

Improve operational efficiency.

Optimize patient flow in hospitals with limited seating.

Deliver a responsive, real-time user experience.

👤 Author
**Prashant Gardhe**

Role: Full Stack Developer

**Key Skills: Java, JavaFX, Firebase, Firebase Firestore, Firebase Authentication
**
📜 License
This project is licensed under the MIT License - see the LICENSE file for details.
---

If you want, I can also **add Firebase setup instructions and UI usage guidelines** so the README looks