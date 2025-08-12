package com.c2w.hospital_dashboard;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.c2w.Controller.AppNavigation;
import com.c2w.firebaseConfig.DataService;
import com.c2w.signup.HospitalLogin;
import com.google.cloud.firestore.DocumentSnapshot;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class Previous {
    private AppNavigation app;
    private Pane view;
    Image bgImage;
    BackgroundImage backgroundImage ;
    Button information_button;
    Button pending_appointment;
    Button completed_appointment;
    DataService dataService;
    ScrollPane scrollPane;
    DatePicker datePicker;
    ChoiceBox<String> select_time_slot;
    VBox appointmentsContainer;
    public Previous(AppNavigation app) {
        this.app = app;
      // initialize();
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

       pending_appointment.setOnAction(new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            app.NavigateToPending();
        }
       });
       information_button.setOnAction(new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            app.NavigateToInformation();
        }
       });
       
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

        HBox selectHBox = new HBox(40,datePicker,select_time_slot);
       selectHBox.setPrefWidth(1920);
       selectHBox.setAlignment(Pos.CENTER);





        view = new Pane(hBox,selectHBox,scrollPane);
       view.setBackground(background);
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


    private void loadAppointments(VBox container) {
        container.getChildren().clear();
        String setkey = null;
        String userKey = HospitalLogin.keygiver(setkey);
        LocalDate date = datePicker.getValue();
        String selectDate = date.toString();
        String selectSlot = select_time_slot.getValue();
        String docKey = userKey+"_"+selectDate+"_"+selectSlot;
        System.out.println(docKey);
        System.out.println(userKey);
        if (userKey != null) {
            System.out.println(userKey);
            try {
                dataService.printDocuments(userKey);
                System.out.println("4444444444444444444444444444444444444444444444444444444444444");
                List<DocumentSnapshot> appointmentDocuments = dataService.getcompletedHospitalData(docKey);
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
        VBox card = new VBox();
        HBox hBox = new HBox(700);
        hBox.setPrefWidth(900);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000; -fx-padding: 10px;");
        card.setPrefWidth(1100);

        
        Label patientNameLabel = new Label("Name: " + appointment.get("name"));
        Label ageLabel = new Label("Age: " + appointment.get("age"));
        Label bloodGroupLabel = new Label("Blood Group: " + appointment.get("bloodGroup"));
        Label sexLabel = new Label("Sex: " + appointment.get("sex"));
        Label phoneLabel = new Label("Phone No: " + appointment.get("phoneNo"));
        Label maritalStatusLabel = new Label("Marital Status: " + appointment.get("maritalStatus"));
        Label issueLabel = new Label("Issue: " + appointment.get("issue"));
        Label statusLabel = new Label("status: "+appointment.get("status"));
        Label medsLabel = new Label("Medications: "+appointment.get("mediactions"));
        
        hBox.getChildren().addAll(patientNameLabel,statusLabel);
        if(medsLabel.getText()==null) {
        card.getChildren().addAll(hBox,ageLabel, bloodGroupLabel, sexLabel, phoneLabel, maritalStatusLabel, issueLabel);
        }else{
            card.getChildren().addAll(hBox, ageLabel, bloodGroupLabel, sexLabel, phoneLabel, maritalStatusLabel, issueLabel,medsLabel);
        }
        return card;
    }



    
}
