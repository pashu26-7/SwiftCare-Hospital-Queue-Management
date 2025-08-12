package com.c2w.firebaseConfig;

import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;




public class DataService {

    private static Firestore db;

    static {
        try {
            initializeFirebase();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void initializeFirebase() throws IOException {
        FileInputStream serviceAccount = new FileInputStream("src//main//resources//javafx-project-c3707-firebase-adminsdk-oq9ac-044e1f8225.json");

        FirebaseOptions options = new FirebaseOptions.Builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .build();

        FirebaseApp.initializeApp(options);
        db = FirestoreClient.getFirestore();
    }

    public void addData(String collection, String document, Map<String, Object> data)
        throws ExecutionException, InterruptedException {
        DocumentReference docRef = db.collection(collection).document(document);
        ApiFuture<WriteResult> result = docRef.set(data);
        result.get(); // Block until complete
    }

    public DocumentSnapshot getData(String collection, String document) throws
        ExecutionException, InterruptedException {
        try {
            DocumentReference docRef = db.collection(collection).document(document);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            return future.get();
        } catch (Exception e) {
            e.printStackTrace(); // Example: Print the stack trace for debugging
            throw e; // Re-throw the exception or handle it based on your application's needs
        }
    }
    public boolean authenticateHospital(String hname, String password) throws ExecutionException, InterruptedException {
    if (hname == null || hname.trim().isEmpty()) {
        System.out.println("Hospital name cannot be empty.");
        return false;
    }

    DocumentSnapshot document = db.collection("hospitals").document(hname).get().get();

    if (document.exists()) {
        String storedPassword = document.getString("password");
        if (storedPassword == null) {
            System.out.println("Password field missing in database for hospital: " + hname);
            return false;
        }
        return password.equals(storedPassword);
    } else {
        System.out.println("No hospital found with name: " + hname);
    }

    return false;
}

    public boolean authenticatePatient(String pname, String password) throws
        ExecutionException, InterruptedException {
        DocumentSnapshot document = db.collection("patients").document(pname).get().get();
        if (document.exists()) {
            //System.out.println("yyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy");
            String storedPassword = document.getString("password");
            return password.equals(storedPassword);
        }
        return false;
    }



    public void deleteProject(String collectionName, String leaderName) throws
        ExecutionException, InterruptedException {
        System.out.println(leaderName);
        ApiFuture<WriteResult> writeResult = db.collection(collectionName).document(leaderName).delete();
        writeResult.get();
    }

    public List<Map<String, Object>> getDataInDescendingOrder(String collectionName,
        String orderByField) throws ExecutionException, InterruptedException {
        List<Map<String, Object>> documentsList = new ArrayList<>();

        // Create a query against the collection
        CollectionReference collection = db.collection(collectionName);
        Query query = collection.orderBy(orderByField, Query.Direction.DESCENDING);

        // Execute the query
        ApiFuture<QuerySnapshot> querySnapshot = query.get();

        for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
            documentsList.add(document.getData());
        }

        return documentsList;
    }

    public void updateData(String collectionName, String documentId, Map<String, Object> updatedData)
        throws ExecutionException, InterruptedException {

        // Reference to the Firestore collection
        CollectionReference collection = db.collection(collectionName);

        // Reference to the document to update
        DocumentReference docRef = collection.document(documentId);

        // Update the document
        ApiFuture<WriteResult> future = docRef.set(updatedData, SetOptions.merge());

        // Wait for the update to complete
        future.get();
    }

    public void addSubDocument(String collection, String document, String subCollection, String subDocument, Map<String, Object> data)throws ExecutionException, InterruptedException {
            DocumentReference docRef = db.collection(collection).document(document).collection(subCollection).document(subDocument);
            ApiFuture<WriteResult> result = docRef.set(data);
             result.get(); // Block until complete
    }
    // public void addSubDocumentPatient(String collection0,String document0,String subcollection1,String subdocument1,String subcollection2,String subdocument2,String subcollection3,String subdocument3,Map<String, Object> data)throws ExecutionException, InterruptedException {
    //         DocumentReference docRef = db.collection(collection0).document(document0).collection(subcollection1).document(subdocument1).collection(subcollection2).document(subdocument2).collection(subcollection3).document(subdocument3);
    //         ApiFuture<WriteResult> result = docRef.set(data);
    //         result.get();
    // }

    public void addSubDocumentPatient(String collection,String documents,Map<String, Object> data) throws InterruptedException, ExecutionException {
        DocumentReference docRef = db.collection(collection).document(documents);
        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();
    }
    public void addSubDocumentPatientPrevious(String collection,String documents,Map<String, Object> data) throws InterruptedException, ExecutionException {
        DocumentReference docRef = db.collection(collection).document(documents);
        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();

    }
    public void addSubDocumentPatientTimeStamp(String collection,String documents,Map<String, Object> data) throws InterruptedException, ExecutionException {
        DocumentReference docRef = db.collection(collection).document(documents);
        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();

    }

    public void addSubDocumentCompletedAppoint(String collection,String document,Map<String, Object> data) throws InterruptedException, ExecutionException {
        DocumentReference docRef = db.collection(collection).document(document);
        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();
    }

    public List<String> getHospitalNames() {
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference hospitals = db.collection("hospitals");

        ApiFuture<QuerySnapshot> query = hospitals.get();
        List<String> hospitalNames = new ArrayList<>();
        try {
            QuerySnapshot querySnapshot = query.get();
            querySnapshot.getDocuments().forEach(document -> {
                hospitalNames.add(document.getString("hospital name"));
            });
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return hospitalNames;
    }
    public DocumentSnapshot  getHospitalData(String hospitalName,LocalDate date ){
        Firestore db = FirestoreClient.getFirestore();
        DocumentReference docRef = db.collection("hospitals").document(hospitalName).collection("dates").document(date.toString());
        try{
           ApiFuture<DocumentSnapshot> future = docRef.get();
           return future.get();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } 
    }


    public List<Map<String, Object>> getAvailableDoctors(String hospitalName, LocalDate date) throws ExecutionException, InterruptedException {
        List<Map<String, Object>> doctorsList = new ArrayList<>();
        DocumentReference dateDocRef = db.collection("hospitals").document(hospitalName).collection("dates").document(date.toString());
        ApiFuture<DocumentSnapshot> future = dateDocRef.get();
        DocumentSnapshot dateDoc = future.get();
    
        if (dateDoc.exists()) {
            List<Map<String, Object>> doctors = (List<Map<String, Object>>) dateDoc.get("Doctors");
            if (doctors != null) {
                doctorsList.addAll(doctors);
            }
        }
        return doctorsList; 
    }


    public void printDocuments(String key) throws ExecutionException, InterruptedException {
             int strLength  = key.length();
             CollectionReference collectionRef = db.collection("pendingAppointments");
             List<String> documentNames = new ArrayList<>();
             QuerySnapshot querySnapshot = collectionRef.get().get();

             for (QueryDocumentSnapshot document : querySnapshot) {
                String subkey = document.getId().substring(0, (strLength));
                if(key.equals(subkey)) {
                 documentNames.add(document.getId());
             }
            }
            for (String element : documentNames) {
                System.out.println(element);
            }
              
              
      }
    public List<DocumentSnapshot> getPatientAppointments(String userKey) throws InterruptedException, ExecutionException {
        List<DocumentSnapshot> appointments = new ArrayList<>();
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference collectionReference = db.collection("pendingAppointments");
        int strLength  = userKey.length();
        QuerySnapshot querySnapshotgetkeys = collectionReference.get().get();
        for (QueryDocumentSnapshot document : querySnapshotgetkeys) {
            String subkey = document.getId().substring(0, (strLength));
            if(userKey.equals(subkey)) {
                DocumentReference patientDocRef = collectionReference.document(document.getId());
                ApiFuture<DocumentSnapshot> docsnapfuture = patientDocRef.get();
                DocumentSnapshot docSnap = docsnapfuture.get();
                appointments.add(docSnap);
         }
        }
        
        return appointments;
    }
    public List<DocumentSnapshot> getPatientAppointmentsPrev(String userKey) throws InterruptedException, ExecutionException {
        List<DocumentSnapshot> appointments = new ArrayList<>();
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference collectionReference = db.collection("patientPrevAppointments");
        int strLength  = userKey.length();
        QuerySnapshot querySnapshotgetkeys = collectionReference.get().get();
        for (QueryDocumentSnapshot document : querySnapshotgetkeys) {
            String subkey = document.getId().substring(0, (strLength));
            if(userKey.equals(subkey)) {
                DocumentReference patientDocRef = collectionReference.document(document.getId());
                ApiFuture<DocumentSnapshot> docsnapfuture = patientDocRef.get();
                DocumentSnapshot docSnap = docsnapfuture.get();
                appointments.add(docSnap);
         }
        } 
        return appointments;
    }
    public List<DocumentSnapshot> getPendingAppointHospital(String userKey) throws InterruptedException, ExecutionException {
        List<DocumentSnapshot> appointments = new ArrayList<>();
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference collectionReference = db.collection("pendingforHospital");
        System.out.println(userKey);
        int strLength  = userKey.length();
        System.out.println(strLength);
        QuerySnapshot querySnapshotgetkeys = collectionReference.get().get();
        for (QueryDocumentSnapshot document : querySnapshotgetkeys) {
            String subkey = document.getId().substring(0, (strLength));
            if(userKey.equals(subkey)) {
                DocumentReference patientDocRef = collectionReference.document(document.getId());
                ApiFuture<DocumentSnapshot> docsnapfuture = patientDocRef.get();
                DocumentSnapshot docSnap = docsnapfuture.get();
                appointments.add(docSnap);
         }
        } 
        return appointments;
    }
    public List<DocumentSnapshot> getcompletedHospitalData(String userKey) throws InterruptedException, ExecutionException {
        List<DocumentSnapshot> appointments = new ArrayList<>();
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference collectionReference = db.collection("completedHospitalappoint");
        System.out.println(userKey);
        int strLength  = userKey.length();
        System.out.println(strLength);
        QuerySnapshot querySnapshotgetkeys = collectionReference.get().get();
        for (QueryDocumentSnapshot document : querySnapshotgetkeys) {
            String subkey = document.getId().substring(0, (strLength));
            if(userKey.equals(subkey)) {
                DocumentReference patientDocRef = collectionReference.document(document.getId());
                ApiFuture<DocumentSnapshot> docsnapfuture = patientDocRef.get();
                DocumentSnapshot docSnap = docsnapfuture.get();
                appointments.add(docSnap);
         }
        } 
        return appointments;

    }


    public String getTimeStamp(String documentKey) {
        try {
            DocumentReference docRef = db.collection("pendingAppointments").document(documentKey);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();
            if (document.exists()) {
                com.google.cloud.Timestamp timestamp = document.getTimestamp("timestamp");
                if (timestamp != null) {
                    return convertTimestampToString(timestamp);
                }
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return null;
    }
    private String convertTimestampToString(com.google.cloud.Timestamp timestamp) {
        Date date = timestamp.toDate();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-a-hh-mm-ss");
        return formatter.format(date);
    }

    public void updateMeds(String docKey,String meds) throws InterruptedException, ExecutionException {
        Map<String,Object>updateData = new HashMap<>();
       updateData.put("Medications", meds);
       updateData.put("status","completed");
       ApiFuture<WriteResult> future = db.collection("pendingAppointments").document(docKey).set(updateData,SetOptions.merge());
       System.out.println("jjjjjjjjjjjjjjjjjjjjjj");
       future.get();
    } 

    public void deleteAppointment(String appointmentId) throws ExecutionException, InterruptedException {
        // Reference to the Firestore collection
        CollectionReference collection = db.collection("pendingforHospital");
        System.out.println(appointmentId);
    
        // Reference to the document to delete
        DocumentReference docRef = collection.document(appointmentId);
    
        // Delete the document
        ApiFuture<WriteResult> future = docRef.delete();
    
        // Wait for the deletion to complete
        future.get();
    
        System.out.println("Appointment with ID: " + appointmentId + " has been deleted from collection: ");
    }

    public void moveDocumentsWithField(List<DocumentSnapshot> documents)throws ExecutionException, InterruptedException {
        for (DocumentSnapshot document : documents) {
            if (document.contains("Medications")) {
                Map<String, Object> data = document.getData();
                DocumentReference newDocRef = db.collection("patientPrevAppointments").document(document.getId());
                ApiFuture<WriteResult> writeResult = newDocRef.set(data);
                writeResult.get();

                // Delete the document from the original collection
                ApiFuture<WriteResult> deleteResult = document.getReference().delete();

                // Wait for the delete to complete
                deleteResult.get();
            }
        }
    }
    public void cancelDocumnet(DocumentSnapshot docs) throws InterruptedException, ExecutionException {
        ApiFuture<WriteResult> deleteResult =  docs.getReference().delete();
        deleteResult.get();

    }
        
    
    
}
