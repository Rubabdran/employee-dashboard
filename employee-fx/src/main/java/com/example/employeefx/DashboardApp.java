package com.example.employeefx;

import com.example.employeefx.views.DepartmentsView;
import com.example.employeefx.views.EmployeesView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class DashboardApp extends Application {

    @Override
    public void start(Stage stage) {
        // Root with gradient background
        StackPane root = new StackPane();
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0ea5e9, #0f766e);");

        // Title
        Text title = new Text("Dashboard");
        title.setStyle("-fx-fill: white; -fx-font-size: 26px; -fx-font-weight: 900;");

        // TabPane
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("""
            -fx-background-color: transparent;
            -fx-padding: 8;
        """);
        // make tabs a bit chunkier
        tabPane.setTabMinHeight(36);
        tabPane.setTabMinWidth(140);

        Tab employeesTab = new Tab("Employees", new EmployeesView().getView());
        Tab departmentsTab = new Tab("Departments", new DepartmentsView().getView());
        tabPane.getTabs().addAll(employeesTab, departmentsTab);

        // Card container for the tabpane so we get nice radius + shadow
        BorderPane tabCard = new BorderPane(tabPane);
        tabCard.setPadding(new Insets(12));
        tabCard.setStyle("""
            -fx-background-color: rgba(255,255,255,0.97);
            -fx-background-radius: 20;
            -fx-border-radius: 20;
            -fx-border-color: rgba(0,0,0,0.06);
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 28, 0.22, 0, 10);
        """);

        // Vertical layout: title on top, card below
        VBox container = new VBox(14, title, tabCard);
        container.setAlignment(Pos.TOP_LEFT);
        container.setFillWidth(true);
        container.setMaxWidth(1100);     // keep it nicely centered / not too wide
        VBox.setMargin(tabCard, new Insets(6, 0, 0, 0));

        root.getChildren().add(container);

        Scene scene = new Scene(root, 1100, 720);
        stage.setScene(scene);
        stage.setTitle("Dashboard • Employee Portal");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
