package com.c2w.hospital_dashboard;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import com.c2w.Controller.AppNavigation;
import com.c2w.firebaseConfig.DataService;
import com.c2w.signup.HospitalLogin;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class Pending {
    private AppNavigation app;
    private Pane view;
    Image bgImage;
    BackgroundImage backgroundImage ;
    Button information_button;
    Button pending_appointment;
    Button completed_appointment;
    ScrollPane scrollPane;
    DataService dataService;
    DatePicker datePicker;
    ChoiceBox<String> select_time_slot;
    VBox appointmentsContainer;
    VBox card;
    String userKey;
    String medications;
    public Pending(AppNavigation app) {
        this.app = app;
      //initialize();
    }
    public Pane getView() {
        return view;
    }
    public void initialize(){
        this.dataService = new DataService();
        bgImage = new Image("images/d3.jpg");
       backgroundImage = new BackgroundImage(bgImage,BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,BackgroundPosition.DEFAULT,new BackgroundSize(BackgroundSize.AUTO,BackgroundSize.AUTO,true,true,true, true));
       Background background = new Background(backgroundImage);
       
       information_button = new Button("Information");
       pending_appointment = new Button("Pending Appointments");
       completed_appointment = new Button("Completed Appointments");
       information_button.setPrefWidth(640);
       pending_appointment.setPrefWidth(640);
       completed_appointment.setPrefWidth(640);
       information_button.setPrefHeight(55);
       pending_appointment.setPrefHeight(55);
       completed_appointment.setPrefHeight(55);
       information_button.setStyle("-fx-font-weight:bold");
       pending_appointment.setStyle(" -fx-font-weight:bold");
       completed_appointment.setStyle("-fx-font-weight:bold");

       completed_appointment.setOnAction(new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            app.NavigateToPrevious();
        }
       });
       information_button.setOnAction(new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            app.NavigateToInformation();
        }
       });

       datePicker = new DatePicker();
       datePicker.setValue(LocalDate.now());
       datePicker.setPrefWidth(175);
       datePicker.setPrefHeight(35);
       datePicker.setStyle("-fx-font-weight:bold");

       select_time_slot = new ChoiceBox<>();
       select_time_slot.getItems().addAll("Select Time Slot");
       select_time_slot.setValue("Select Time Slot");
       select_time_slot.setPrefHeight(35);
       select_time_slot.setPrefWidth(175);
       select_time_slot.setStyle("-fx-background-color:Pink; -fx-font-weight:bold");

       HBox selectHBox = new HBox(40,datePicker,select_time_slot);
       selectHBox.setPrefWidth(1920);
       selectHBox.setAlignment(Pos.CENTER);

             
       HBox hBox = new HBox(information_button,pending_appointment,completed_appointment);
       hBox.setLayoutY(993);

        scrollPane = new ScrollPane();
        scrollPane.setPrefSize(1100,800);
        scrollPane.setLayoutY(100);
        scrollPane.setLayoutX(600);
        appointmentsContainer = new VBox(10);
        appointmentsContainer.setPadding(new Insets(10));
        appointmentsContainer.setAlignment(Pos.CENTER);
        loadAppointments(appointmentsContainer);
        scrollPane.setContent(appointmentsContainer);

        select_time_slot.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            loadAppointments(appointmentsContainer);
            scrollPane.setContent(appointmentsContainer);   
        });
    
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateAvailableTimeSlots();
            
        });
    
        updateAvailableTimeSlots();
       view = new Pane(hBox,selectHBox,scrollPane);
       view.setBackground(background);
    }

    private void loadAppointments(VBox container) {
        container.getChildren().clear();
        String setkey = null;
        userKey = HospitalLogin.keygiver(setkey);
        LocalDate date = datePicker.getValue();
        String selectDate = date.toString();
        String selectSlot = select_time_slot.getValue();
        String docKey = userKey+"_"+selectDate+"_"+selectSlot;
        System.out.println(docKey);
        if (docKey != null) {
            System.out.println(docKey);
            try {
                System.out.println("4444444444444444444444444444444444444444444444444444444444444");
                List<DocumentSnapshot> appointmentDocuments = dataService.getPendingAppointHospital(docKey);
                for (DocumentSnapshot doc : appointmentDocuments) {
                    System.out.println("kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk");
                    Map<String, Object> appointment = doc.getData();
                    if (appointment != null) {
                        
                        VBox appointmentCard = createAppointmentCard(appointment,container);
                        container.getChildren().add(appointmentCard);
                        
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private VBox createAppointmentCard(Map<String, Object> appointment,VBox container) {
        card = new VBox();
        HBox hBox = new HBox(20);
        hBox.setPrefWidth(900);
        HBox hBox2 = new HBox(20);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000; -fx-padding: 10px;");
        card.setPrefWidth(1100);

         Label patientNameLabel = new Label("Name: " + appointment.get("name"));
        Label ageLabel = new Label("Age: " + appointment.get("age"));
        Label bloodGroupLabel = new Label("Blood Group: " + appointment.get("bloodGroup"));
        Label sexLabel = new Label("Sex: " + appointment.get("sex"));
        Label phoneLabel = new Label("Phone No: " + appointment.get("phoneNo"));
        Label maritalStatusLabel = new Label("Marital Status: " + appointment.get("maritalStatus"));
        Label issueLabel = new Label("Issue: " + appointment.get("issue"));
        //Label statusLabel = new Label("status : "+appointment.get("status"));
        Button mark_complete = new Button("Mark as Complete");

        Button addMedicationButton = new Button("Add Medication");
        Label medicationLabel = new Label("Medications: None");

        // addMedicationButton.setOnAction(e -> {
        //     TextInputDialog dialog = new TextInputDialog();
        //     dialog.setTitle("Add Medication");
        //     dialog.setHeaderText("Add Medication for " + appointment.get("name"));
        //     dialog.setContentText("Enter Medication:");

        //     dialog.showAndWait().ifPresent(medication -> {
        //         if (!medication.isEmpty()) {
        //             medicationLabel.setText("Medications: " + medication);
        //         }
        //     });
        // });
        addMedicationButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Add Medication");
            dialog.setHeaderText("Add Medication for " + appointment.get("name"));
            dialog.setContentText("Enter Medication:");
        
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(medication -> {
                if (!medication.isEmpty()) {
                    medicationLabel.setText("Medications: " + medication);
                    System.out.println("Medication added: " + medication);
                    medications = medication;
                    String  adderKey = appointment.get("name") +"_"+userKey+"_"+appointment.get("date")+"_"+appointment.get("time slot");
                    System.out.println(adderKey);
                    try {
                        dataService.updateMeds(adderKey,medication);
                    } catch (InterruptedException e1) {
                        
                        e1.printStackTrace();
                } catch (ExecutionException e1) {
                        e1.printStackTrace();
                    }    
                
                }
            });
        });
        mark_complete.setOnAction(e -> {
            try {
                Timestamp timestamp = (Timestamp) appointment.get("timestamp");
                System.out.println(timestamp);
                String outputTimestamp = convertTimestampToString(timestamp);
                System.out.println(outputTimestamp);
                String deleteKey = userKey + "_"+appointment.get("date")+"_"+appointment.get("time slot")+"_"+outputTimestamp;
                Map<String, Object> appointmentDetails = new HashMap<>();
                appointmentDetails.put("date",appointment.get("date"));
                appointmentDetails.put("timeSlot",appointment.get("time slot"));
                appointmentDetails.put("name",appointment.get("name"));
                appointmentDetails.put("age",appointment.get("age"));
                appointmentDetails.put("bloodGroup",appointment.get("bloodGroup"));
                appointmentDetails.put("sex", appointment.get("sex"));
                appointmentDetails.put("phoneNo", appointment.get("phoneNo"));
                appointmentDetails.put("maritalStatus",appointment.get("maritalStatus"));
                appointmentDetails.put("issue",appointment.get("issue"));
                appointmentDetails.put("mediactions",medications);
                appointmentDetails.put("status","completed");
                String datasetter = userKey+"_"+appointment.get("date")+"_"+appointment.get("time slot")+outputTimestamp;
                dataService.addSubDocumentCompletedAppoint("completedHospitalappoint",datasetter,appointmentDetails);
                dataService.deleteAppointment(deleteKey);
                container.getChildren().remove(card);
                System.out.println("Appointment marked as complete and deleted: " + deleteKey);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        

        HBox healHBox = new HBox(10,addMedicationButton,mark_complete);

        HBox issueHBox = new HBox(600,issueLabel,healHBox);

        

        card.getChildren().addAll(hBox2, patientNameLabel, ageLabel, bloodGroupLabel, sexLabel, phoneLabel, maritalStatusLabel, issueHBox);
        
        
        return card;
    }

    private void updateAvailableTimeSlots() {
        String setterKey = null;
        String selectedHospital = HospitalLogin.keygiver(setterKey);
        LocalDate selectedDate = datePicker.getValue();
        System.out.println(selectedHospital);
        System.out.println(selectedDate);
        

        if (selectedHospital != null && !selectedHospital.equals("Select Hospital") && selectedDate != null) {
            DocumentSnapshot hospitalData = dataService.getHospitalData(selectedHospital, selectedDate);

            if (hospitalData != null) {
                String openingTime = hospitalData.getString("openingTime");
                String closingTime = hospitalData.getString("closingTime");
                System.out.println(openingTime);
                System.out.println(closingTime);

                if (openingTime != null && closingTime != null) {
                    List<String> timeSlots = calculateTimeSlots(openingTime, closingTime);
                    System.out.println(timeSlots.toString());
                    select_time_slot.getItems().clear();
                    select_time_slot.getItems().add("Select Time Slot");
                    select_time_slot.setValue("Select Time Slot");
                    select_time_slot.getItems().addAll(timeSlots);
                    select_time_slot.setValue("Select Time Slot");
                }
            }
        }
    }

    private List<String> calculateTimeSlots(String openingTime, String closingTime) {
        List<String> timeSlots = new ArrayList<>();

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        LocalTime startTime = LocalTime.parse(openingTime.toUpperCase(), timeFormatter);
        LocalTime endTime = LocalTime.parse(closingTime.toUpperCase(), timeFormatter);

        while (startTime.isBefore(endTime)) {
            LocalTime slotEndTime = startTime.plusHours(2);
            if (slotEndTime.isAfter(endTime)) {
                slotEndTime = endTime;
            }

            timeSlots.add(startTime.format(timeFormatter) + "-" + slotEndTime.format(timeFormatter));
            startTime = slotEndTime;
        }

        return timeSlots;
    }

    // public static String convertTimestampToString(String timestamp) {
    //     // Define the input format
    //     DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm:ss a zzz", Locale.ENGLISH);
    //     // Parse the input timestamp to a ZonedDateTime
    //     ZonedDateTime zonedDateTime = ZonedDateTime.parse(timestamp, inputFormatter);
    //     // Define the output format
    //     DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    //     // Format the ZonedDateTime to the desired string format
    //     return outputFormatter.format(zonedDateTime);
    // }
    // public static String convertTimestampToString(Timestamp timestamp) {
    //     // Convert Timestamp to Instant
    //     Instant instant = timestamp.toDate().toInstant();
    //     // Convert Instant to ZonedDateTime
    //     ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("UTC"));
    //     // Define the output format
    //     DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-'AM'-hh-mm-ss", Locale.ENGLISH);
    //     // Format the ZonedDateTime to the desired string format
    //     return outputFormatter.format(zonedDateTime);
    // }



    public static String convertTimestampToString(Timestamp timestamp) {
        // Convert Timestamp to Instant
        Instant instant = timestamp.toDate().toInstant();
        // Convert Instant to ZonedDateTime with system default time zone
        ZonedDateTime zonedDateTime = instant.atZone(ZoneId.systemDefault());
        // Define the output format with AM/PM correctly handled
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-a-hh-mm-ss", Locale.ENGLISH);
        // Format the ZonedDateTime to the desired string format
        return outputFormatter.format(zonedDateTime).toUpperCase();
    }
    

    
}
