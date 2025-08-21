package com.example.employeefx.views;

import com.example.employeefx.Department;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Comparator;
import java.util.List;

public class DepartmentsView {

    private final TableView<Department> table = new TableView<>();
    private final ObservableList<Department> data = FXCollections.observableArrayList();
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final String BASE = "http://localhost:8080";

    public Node getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(255,255,255,0.7), rgba(255,255,255,0.7));");

        Text header = new Text("Departments");
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-fill: #0f172a;");
        Label sub = new Label("Create, rename, and remove departments.");
        sub.setStyle("-fx-text-fill: #64748b;");
        VBox headerBox = new VBox(2, header, sub);

        // Toolbar — removed Refresh button
        Button addBtn     = new Button("＋ Add");
        Button editBtn    = new Button("✎ Rename");
        Button deleteBtn  = new Button("🗑 Delete");
        styleBtnPrimary(addBtn);
        styleBtnDefault(editBtn);
        styleBtnDanger(deleteBtn);

        Label status = new Label();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(8, addBtn, editBtn, deleteBtn, spacer, status);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10));
        toolbar.setStyle("""
            -fx-background-color: rgba(255,255,255,0.95);
            -fx-background-radius: 16;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 16, 0.2, 0, 6);
        """);

        VBox top = new VBox(12, headerBox, toolbar);

        TableColumn<Department, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getDeptId() == null ? 0L : c.getValue().getDeptId()));
        TableColumn<Department, String> nameCol = new TableColumn<>("Department Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getDeptName())));

        table.getColumns().addAll(idCol, nameCol);
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setStyle("-fx-background-color: transparent;");

        VBox tableCard = new VBox(table);
        tableCard.setPadding(new Insets(0));
        tableCard.setStyle("""
            -fx-background-color: rgba(255,255,255,0.97);
            -fx-background-radius: 18;
            -fx-border-radius: 18;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 20, 0.2, 0, 8);
        """);

        root.setTop(top);
        root.setCenter(tableCard);

        // Add space between toolbar (nav bar) and table
        BorderPane.setMargin(tableCard, new Insets(16, 0, 0, 0));

        // Actions (each one runs and then reloads the table)
        addBtn.setOnAction(e -> {
            String name = prompt("New department name:");
            if (name != null && !name.isBlank()) {
                reload(status, () -> {
                    Department d = null;
                    try {
                        d = createDepartment(name.trim());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                    status.setText("Created department ID " + d.getDeptId());
                });
            }
        });

        editBtn.setOnAction(e -> {
            Department sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Select a row to rename."); return; }
            String name = prompt("Rename department:", sel.getDeptName());
            if (name != null && !name.isBlank()) {
                reload(status, () -> {
                    Department d = null;
                    try {
                        d = updateDepartment(sel.getDeptId(), name.trim());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                    status.setText("Renamed to: " + d.getDeptName());
                });
            }
        });

        deleteBtn.setOnAction(e -> {
            Department sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { alert("Select a row to delete."); return; }
            if (confirm("Delete department '" + sel.getDeptName() + "'?")) {
                reload(status, () -> {
                    try {
                        deleteDepartment(sel.getDeptId());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                    status.setText("Deleted department ID " + sel.getDeptId());
                });
            }
        });

        // Initial load
        reload(status, null);

        return root;
    }

    /* -------- Reload helper -------- */

    /**
     * Reloads departments list; if action != null, runs it before fetching fresh data.
     * Preserves any action message and appends the 'Loaded N departments' note.
     */
    private void reload(Label status, Runnable action) {
        safe(status, () -> {
            if (action != null) action.run();
            try {
                fetchDepartments();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            String prev = status.getText();
            String loaded = "Loaded " + data.size() + " departments.";
            status.setText((prev == null || prev.isBlank()) ? loaded : (prev + "  •  " + loaded));
        });
    }

    /* -------- HTTP -------- */

    private void fetchDepartments() throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE + "/api/departments")).GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        List<Department> list = mapper.readValue(res.body(), new TypeReference<List<Department>>() {});
        list.sort(Comparator.comparing(d -> nz(d.getDeptName()).toLowerCase()));
        data.setAll(list);
    }

    private Department createDepartment(String name) throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of("deptName", name));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/departments"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 201) throw new RuntimeException("HTTP " + res.statusCode());
        return mapper.readValue(res.body(), Department.class);
    }

    private Department updateDepartment(Long id, String name) throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of("deptName", name, "deptId", id));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/departments/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode());
        return mapper.readValue(res.body(), Department.class);
    }

    private void deleteDepartment(Long id) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/departments/" + id))
                .DELETE().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 204) throw new RuntimeException("HTTP " + res.statusCode());
    }

    /* -------- Helpers -------- */
    private void safe(Label status, Runnable r) {
        try { r.run(); } catch (Exception ex) { ex.printStackTrace(); status.setText("Error: " + ex.getMessage()); alert("Error: " + ex.getMessage()); }
    }
    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }
    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null); return a.showAndWait().filter(bt -> bt == ButtonType.OK).isPresent();
    }
    private String prompt(String title) { return prompt(title, ""); }
    private String prompt(String title, String def) {
        TextInputDialog d = new TextInputDialog(def);
        d.setHeaderText(title); d.setTitle("Department"); d.setContentText(null);
        return d.showAndWait().orElse(null);
    }
    private String nz(String s) { return s == null ? "" : s; }

    // inline style helpers
    private void styleBtnDefault(Button b) {
        b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #0ea5e9;
        """);
        b.setOnMouseEntered(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #0284c7;
        """));
        b.setOnMouseExited(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #0ea5e9;
        """));
    }
    private void styleBtnPrimary(Button b) {
        b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #14b8a6;
        """);
        b.setOnMouseEntered(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #0d9488;
        """));
        b.setOnMouseExited(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #14b8a6;
        """));
    }
    private void styleBtnDanger(Button b) {
        b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #ef4444;
        """);
        b.setOnMouseEntered(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #dc2626;
        """));
        b.setOnMouseExited(ev -> b.setStyle("""
            -fx-background-radius: 12;
            -fx-padding: 8 14;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-background-color: #ef4444;
        """));
    }
}
