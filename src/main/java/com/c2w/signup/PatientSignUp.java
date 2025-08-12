package com.c2w.signup;

import java.util.HashMap;
import java.util.Map;

import com.c2w.Controller.AppNavigation;
import com.c2w.firebaseConfig.DataService;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;


public class PatientSignUp {
  
  private AppNavigation app;
  private Pane view ;
  Image bgImage;
  BackgroundImage backgroundImage ;
  public PatientSignUp(AppNavigation app){
    this.app=app;
    initilize();
  }
  public void initilize(){
   

    GridPane gridPane = new GridPane();
    gridPane.setPadding(new Insets(20)); // Padding around the grid
    gridPane.setHgap(10); // Horizontal gap between columns
    gridPane.setVgap(10); // Vertical gap between rows

    Label titleLabel = new Label("SignUp");
    titleLabel.setTextFill(Color.DARKGREEN);
    titleLabel.setFont(new Font("Cooper Black", 40));
    titleLabel.setLayoutX(940);
    titleLabel.setLayoutY(220);
  //  GridPane.setConstraints(titleLabel, 6, 4); 


    Label nameLabel = new Label("Name:");
    nameLabel.setFont(new Font(17));
    GridPane.setConstraints(nameLabel, 6, 10); // (column, row)

    Label numLabel = new Label("Mobile Number:");
    numLabel.setFont(new Font(17));
    GridPane.setConstraints(numLabel, 6, 11);


    Label emailLabel = new Label("Email_Id:");
    emailLabel.setFont(new Font(17));
    GridPane.setConstraints(emailLabel, 6, 12);

    Label passLabel = new Label("Password:");
    passLabel.setFont(new Font(17));
    GridPane.setConstraints(passLabel, 6, 13);

    Label confpassLabel = new Label("Confirm Password:");
    confpassLabel.setFont(new Font(17));
    GridPane.setConstraints(confpassLabel, 6, 14);

    TextField nameField = new TextField();
    GridPane.setConstraints(nameField, 7, 10);
    nameField.setPromptText("Name");

    TextField numField = new TextField();
    GridPane.setConstraints(numField, 7, 11);
    numField.setPromptText("Moblie Number");
    
    TextField mailField = new TextField();
    GridPane.setConstraints(mailField, 7, 12);
    mailField.setPromptText("Email Id");

    PasswordField passField = new PasswordField();
    GridPane.setConstraints(passField, 7, 13);
    passField.setPromptText("Password");

    PasswordField conpassField = new PasswordField();
    GridPane.setConstraints(conpassField, 7, 14);
    conpassField.setPromptText("Confirm Password");

    Button signuupButton = new Button(" SignUp ");
    signuupButton.setLayoutX(1000);
    signuupButton.setLayoutY(550);
    signuupButton.setFont(new Font(15));
    signuupButton.setFont(Font.font("Arial",FontWeight.BOLD,15));

    Button loginButton = new Button("Login");
    loginButton.setFont(new Font(10));
    loginButton.setLayoutX(950);
    loginButton.setLayoutY(600);
    loginButton.setFont(Font.font("Arial", FontWeight.BOLD,15));

    loginButton.setOnAction(new EventHandler<ActionEvent>() {

      @Override
      public void handle(ActionEvent event) {
          app.NavigateToLogin();
      }
      
    });
    signuupButton.setOnAction(new EventHandler<ActionEvent>() {

      @Override
      public void handle(ActionEvent event) {
        if(passField.getText().equals(conpassField.getText())){
          handleSignup(nameField.getText(),numField.getText(),mailField.getText(),passField.getText());
       }else {
               System.out.println("Passwords misMatched");
       }
      }
      
    });
    
    Text txtlogin = new Text("Already have an account");
    txtlogin.setFont(new Font(15));
    txtlogin.setLayoutX(900);
    txtlogin.setLayoutY(700);

    HBox hBox = new HBox(10,txtlogin,loginButton);
    hBox.setLayoutX(900);
    hBox.setLayoutY(600);

    Text txt = new Text(" ");
    gridPane.getChildren().addAll(nameLabel, emailLabel, numLabel,passLabel,confpassLabel,nameField, numField,passField ,mailField,conpassField);
    gridPane.add(txt,110,70);
    gridPane.setLayoutX(750);
    gridPane.setLayoutY(200);

    
       bgImage = new Image("images/d12.jpg");
       backgroundImage = new BackgroundImage(bgImage,BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,BackgroundPosition.DEFAULT,new BackgroundSize(BackgroundSize.AUTO,BackgroundSize.AUTO,true,true,true, true));
       Background background = new Background(backgroundImage);
    
    view=new Pane(gridPane,titleLabel,signuupButton,hBox);
    view.setBackground(background);
    // view.setLayoutX(400);
    // view.setLayoutY(600);

  }

  private void handleSignup(String username,String mobnumber,String email,String password) {
        DataService dataService;
        try {
            dataService = new DataService();
            Map<String, Object> data = new HashMap<>();
            data.put("password",password);
            data.put("username", username);
            data.put("email",email);
            data.put("phone number",mobnumber);
            dataService.addData("patients", username,data);
            System.out.println("Patient registered successfully");
            app.NavigateToLogin();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
}
        
    public Pane getView(){
      return view;
    }
    

}
