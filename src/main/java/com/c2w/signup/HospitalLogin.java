

package com.c2w.signup;

import java.util.concurrent.ExecutionException;

import com.c2w.Controller.AppNavigation;
import com.c2w.firebaseConfig.DataService;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HospitalLogin {

    private AppNavigation app;
    private GridPane view;
    private DataService dataService;
    public static String key;
    public static String mainkey;

    public HospitalLogin(AppNavigation app) {
        this.app = app;
        initialize();
    }

    public void initialize() {
        dataService = new DataService();

        TextField email = new TextField();
        email.setPromptText("Hospital Name/User Name");
        email.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        email.setPrefWidth(250);
        email.setPrefHeight(30);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        password.setPrefHeight(30);
        password.setPrefWidth(250);

        Label loginLabel = new Label("     Login");
        loginLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 40));
        loginLabel.setTextFill(Color.GREEN);

        Button loginButton = new Button("  Login  ");
        Button signUpButton = new Button("  SignUp  ");
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        signUpButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        loginButton.setStyle("-fx-background-color:#87986a ; -fx-text-fill:green;");
        signUpButton.setStyle("-fx-background-color:#87986a ; -fx-text-fill:green;");

        loginButton.setOnAction(event -> {
            String hname = email.getText().trim();
            String pass = password.getText().trim();
            if (hname.isEmpty() || pass.isEmpty()) {
                showAlert("Input Error", "Please enter both Hospital Name and Password.");
                return;
            }
            handleLogin(hname, pass);
            email.clear();
            password.clear();
        });

        signUpButton.setOnAction(event -> {
            app.navigateToOption();
            email.clear();
            password.clear();
        });

        HBox hBox = new HBox(80, loginButton, signUpButton);
        VBox vBox = new VBox(40, email, password, hBox);

        view = new GridPane();
        view.setHgap(10);
        view.setVgap(10);
        view.add(hBox, 35, 27);
        view.add(loginLabel, 35, 15);
        view.setPadding(new Insets(10));
        view.add(vBox, 35, 20);
        view.setStyle("-fx-background-image:url(images/peakpx.jpg); -fx-background-repeat:no-repeat");
    }

    private void handleLogin(String hname, String password) {
        try {
            if (dataService.authenticateHospital(hname, password)) {
                key = hname;
                keygiver(key);
                System.out.println("key == " + key);
                System.out.println("Hospital verified");
                app.NavigateToInformation();

            } else if (dataService.authenticatePatient(hname, password)) {
                key = hname;
                keygiver(key);
                System.out.println("key == " + key);
                app.NavigateToBook();
                System.out.println("Patient verified");

            } else {
                System.out.println("Invalid credentials");
                key = null;
                showAlert("Login Failed", "Invalid hospital/patient credentials.");
            }
        } catch (ExecutionException | InterruptedException ex) {
            ex.printStackTrace();
            showAlert("Error", "Something went wrong during login.");
        }
    }

    public static String keygiver(String setterkey) {
        mainkey = setterkey;
        return mainkey;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public GridPane getView() {
        return view;
    }
}
