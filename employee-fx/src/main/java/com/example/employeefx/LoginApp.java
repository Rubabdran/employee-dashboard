package com.example.employeefx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LoginApp extends Application {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void start(Stage stage) {
        // Title + subtitle
        Text title = new Text("Employee Dashboard");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: 800; -fx-fill: #0f172a;");

        Label sub = new Label("Let's Sign in ");
        sub.setStyle("-fx-text-fill: #64748b;");

        // Inputs
        TextField usernameField = new TextField(); //text field
        usernameField.setPromptText("Username"); // placeholder
        styleInput(usernameField); // rounded style

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleInput(passwordField);//same style for username

        Button loginBtn = new Button("Login"); // create button
        styleButtonPrimary(loginBtn); // style button and hover effect

        Label resultLabel = new Label(); // label to show errors
        resultLabel.setWrapText(true); // allow long message
        resultLabel.setStyle("-fx-text-fill: #ef4444;"); // red text style

        loginBtn.setOnAction(e -> { // when login button click
            try {
                var payload = mapper.createObjectNode(); // create empty json object
                payload.put("userName", usernameField.getText()); // add username from input
                payload.put("password", passwordField.getText()); // add password from input
                String json = mapper.writeValueAsString(payload); // convert object json to string

                HttpRequest request = HttpRequest.newBuilder() // build http post request
                        .uri(URI.create("http://localhost:8080/api/users/login")) // backend login endpoint
                        .header("Content-Type", "application/json") //  tell server we are sending json
                        .POST(HttpRequest.BodyPublishers.ofString(json)) // set post body to the json string
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString()); // get body as string

                if (response.statusCode() == 200) { // If server replied OK
                    JsonNode node = mapper.readTree(response.body());
                    boolean ok = node.path("ok").asBoolean(false);// Read boolean field "ok" (default false)
                    if (ok) {
                        stage.close(); // If credentials are valid close login window
                        new DashboardApp().start(new Stage()); // Open the dashboard in a new Stage
                    } else {  // not OK
                        resultLabel.setText("Wrong username or password."); // show error
                    }
                } else { // not 200 status
                    resultLabel.setText("Login error: HTTP " + response.statusCode()); // show status
                }
            } catch (Exception ex) { // any other exception json/network.. etc
                ex.printStackTrace();
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        // Card layout
        VBox form = new VBox(12, title, sub, usernameField, passwordField, loginBtn, resultLabel);
        form.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(16, form);
        card.setMaxWidth(420);
        card.setPadding(new Insets(24));
        card.setStyle("""
            -fx-background-color: rgba(255,255,255,0.97);
            -fx-background-radius: 18;
            -fx-border-radius: 18;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 24, 0.18, 0, 8);
        """);

        // Center on gradient background
        StackPane center = new StackPane(card);
        center.setPadding(new Insets(40));
        center.setStyle("-fx-background-color: linear-gradient(to bottom right, #0ea5e9, #0f766e);");

        // Scene
        Scene scene = new Scene(center, 900, 620);
        stage.setScene(scene);
        stage.setTitle("Login • Employee Portal");
        stage.show();
    }

    // ---------- tiny style helpers ----------
    private void styleInput(Control c) {
        c.setStyle("""
            -fx-background-radius: 12;
            -fx-border-radius: 12;
            -fx-padding: 10 12 10 12;
            -fx-background-color: #ffffff;
            -fx-border-color: #e2e8f0;
        """);
        c.focusedProperty().addListener((obs, a, b) -> {
            if (b) {
                c.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-padding: 10 12 10 12;
                    -fx-background-color: #ffffff;
                    -fx-border-color: #14b8a6;
                    -fx-effect: dropshadow(gaussian, rgba(20,184,166,0.18), 16, 0.2, 0, 4);
                """);
            } else {
                c.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-padding: 10 12 10 12;
                    -fx-background-color: #ffffff;
                    -fx-border-color: #e2e8f0;
                """);
            }
        });
    }

    private void styleButtonPrimary(Button b) {
        b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 10 16;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #14b8a6;
        """);
        b.setOnMouseEntered(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 10 16;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #0d9488;
        """));
        b.setOnMouseExited(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 10 16;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #14b8a6;
        """));
    }

    public static void main(String[] args) { launch(args); }
}
