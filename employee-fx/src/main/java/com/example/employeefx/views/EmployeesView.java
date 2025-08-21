package com.example.employeefx.views;

import com.example.employeefx.Department;
import com.example.employeefx.Employee;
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
import javafx.util.StringConverter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

public class EmployeesView {

    private final TableView<Employee> table = new TableView<>(); // table UI
    private final ObservableList<Employee> data = FXCollections.observableArrayList(); // Backing data for table
    private final ObservableList<Department> departments = FXCollections.observableArrayList(); // dept choices
    private final ObservableList<Employee> managers = FXCollections.observableArrayList(); // manager choices

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final String BASE = "http://localhost:8080";

    public Node getView() { // build and return the view root
        BorderPane root = new BorderPane(); // border layout "top / bottom..."
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(255,255,255,0.7), rgba(255,255,255,0.7));");

        // Header
        Text header = new Text("Employees");
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-fill: #0f172a;");
        Label sub = new Label("Create, edit, and manage your team.");
        sub.setStyle("-fx-text-fill: #64748b;");
        VBox headerBox = new VBox(2, header, sub);

        // Toolbar
        Button addBtn     = new Button("＋ Add");
        Button editBtn    = new Button("✎ Edit");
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

        // Table
        TableColumn<Employee, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleLongProperty // How to read value per row
                (c.getValue().getEmpId() == null ? 0L : c.getValue().getEmpId()));

        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getEmpName())));

        TableColumn<Employee, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getEmpEmail())));

        TableColumn<Employee, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDepartment() != null ? nz(c.getValue().getDepartment().getDeptName()) : "-"));

        TableColumn<Employee, String> mgrCol = new TableColumn<>("Manager");
        mgrCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getManager() != null ? nz(c.getValue().getManager().getEmpName()) : "-"));

        table.getColumns().addAll(idCol, nameCol, emailCol, deptCol, mgrCol);
        table.setItems(data); // bind table row to data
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

        // Add space between the toolbar (nav bar) and the table
        BorderPane.setMargin(tableCard, new Insets(16, 0, 0, 0));

        // Actions
        //add btn
        addBtn.setOnAction(e -> reload(status, () -> {
            Optional<Employee> res = null;
            try {
                res = showEmployeeDialog(null); // Open dialog with empty initial
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            if (res.isPresent()) { //If user clicked Save hold serer to create entity
                Employee created = null;
                try {
                    created = createEmployee(res.get());
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
                status.setText("Created employee ID " + created.getEmpId());
            }
        }));

        //edit btn
        editBtn.setOnAction(e -> reload(status, () -> {
            Employee selected = table.getSelectionModel().getSelectedItem(); // get selected row
            if (selected == null) { alert("Select a row to edit."); return; }
            Optional<Employee> res = null;
            try {
                res = showEmployeeDialog(selected); // open dialog with current values
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            if (res.isPresent()) { // if clicked save hold sever to update entity
                Employee updated = null;
                try {
                    updated = updateEmployee(selected.getEmpId(), res.get());
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
                status.setText("Updated employee ID " + updated.getEmpId());
            }
        }));

        //delete btn
        deleteBtn.setOnAction(e -> reload(status, () -> {
            Employee selected = table.getSelectionModel().getSelectedItem(); //get selected row
            if (selected == null) { alert("Select a row to delete."); return; }
            if (confirm("Delete employee '" + selected.getEmpName() + "'?")) {
                try {
                    deleteEmployee(selected.getEmpId()); // DELETE /api/employees/{id}
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
                status.setText("Deleted employee ID " + selected.getEmpId());
            }
        }));

        // initial load
        reload(status, null);

        return root;
    }

    /* ---------------------- Reload helper ---------------------- */

    /**
     * Reloads departments, managers, and employees.
     * If action != null, runs the action before refreshing the table.
     */
    private void reload(Label status, Runnable action) {
        safe(status, () -> {
            if (action != null) action.run(); // do add/edit/delete first (server state)
            try {
                fetchDepartments();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                fetchManagers();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                fetchEmployees();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            status.setText("Loaded " + data.size() + " employees.");
        });
    }

    /* ---------------------- HTTP calls ---------------------- */

    private void fetchEmployees() throws Exception {
        HttpRequest req = HttpRequest.newBuilder() // Load employees to table
                .uri(URI.create(BASE + "/api/employees"))
                .GET().build();// GET request
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        List<Employee> list = mapper.readValue(res.body(), new TypeReference<List<Employee>>() {}); // JSON -> List<Employee>

        // defensive: remove any null entries the backend might return
        list = list.stream().filter(Objects::nonNull).collect(Collectors.toList());
        list.sort(Comparator.comparing(e -> nz(e.getEmpName()).toLowerCase()));
        data.setAll(list);
    }

    private void fetchDepartments() throws Exception { // Load departments picker list
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/departments"))
                .GET().build(); // get
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString()); //send
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        List<Department> list = mapper.readValue(res.body(), new TypeReference<List<Department>>() {}); // JSON -> List<Department>
        list = list.stream().filter(Objects::nonNull).collect(Collectors.toList()); // drop null
        list.sort(Comparator.comparing(d -> nz(d.getDeptName()).toLowerCase())); // sort by name
        departments.setAll(list);
    }

    private void fetchManagers() throws Exception {
        HttpRequest req = HttpRequest.newBuilder() // Load managers picker list
                .uri(URI.create(BASE + "/api/employees")) // Reuse employees endpoint
                .GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        List<Employee> list = mapper.readValue(res.body(), new TypeReference<List<Employee>>() {}); // JSON -> List<Employee>
        // defensive: remove nulls
        list = list.stream().filter(Objects::nonNull).collect(Collectors.toList());
        list.sort(Comparator.comparing(e -> nz(e.getEmpName()).toLowerCase()));
        managers.setAll(list);
    }

    private Employee createEmployee(Employee payload) throws Exception { // POST new employee
        String url = BASE + "/api/employees" + toRelParams(payload);
        String body = mapper.writeValueAsString(simpleBody(payload));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 201)
            throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        return mapper.readValue(res.body(), Employee.class);
    }

    private Employee updateEmployee(Long id, Employee payload) throws Exception {
        String url = BASE + "/api/employees/" + id + toRelParams(payload);
        String body = mapper.writeValueAsString(simpleBody(payload));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200)
            throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        return mapper.readValue(res.body(), Employee.class);
    }

    private void deleteEmployee(Long id) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/employees/" + id))
                .DELETE().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 204)
            throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
    }

    /* ---------------------- Dialog ---------------------- */

    private Optional<Employee> showEmployeeDialog(Employee initial) throws Exception {
        // ensure pick lists are available
        if (departments.isEmpty()) fetchDepartments();
        if (managers.isEmpty()) fetchManagers();

        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle(initial == null ? "Add Employee" : "Edit Employee");

        ButtonType okType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        TextField nameTf = new TextField(initial != null ? nz(initial.getEmpName()) : "");
        TextField emailTf = new TextField(initial != null ? nz(initial.getEmpEmail()) : "");
        styleInput(nameTf);
        styleInput(emailTf);

        ComboBox<Department> deptCb = new ComboBox<>(departments);
        deptCb.setConverter(new StringConverter<>() {
            @Override public String toString(Department d) { return d == null ? "-" : nz(d.getDeptName()); }
            @Override public Department fromString(String s) { return null; }
        });
        styleCombo(deptCb);
        if (initial != null && initial.getDepartment() != null) {
            departments.stream()
                    .filter(Objects::nonNull)
                    .filter(d -> d.getDeptId() != null && d.getDeptId().equals(initial.getDepartment().getDeptId()))
                    .findFirst().ifPresent(deptCb::setValue);
        }

        // Build manager items defensively: [null (No manager), all non-null managers]
        ComboBox<Employee> mgrCb = new ComboBox<>();
        List<Employee> mgrItems = new ArrayList<>();
        mgrItems.add(null); // "No manager" option
        mgrItems.addAll(managers.stream().filter(Objects::nonNull).collect(Collectors.toList()));
        mgrCb.setItems(FXCollections.observableArrayList(mgrItems));

        mgrCb.setConverter(new StringConverter<>() {
            @Override public String toString(Employee e) { return e == null ? "-" : nz(e.getEmpName()); }
            @Override public Employee fromString(String s) { return null; }
        });
        styleCombo(mgrCb);

        // Preselect current manager (if any) safely
        if (initial != null && initial.getManager() != null && initial.getManager().getEmpId() != null) {
            Long wantedId = initial.getManager().getEmpId();
            mgrCb.getItems().stream()
                    .filter(Objects::nonNull)
                    .filter(m -> m.getEmpId() != null && m.getEmpId().equals(wantedId))
                    .findFirst()
                    .ifPresent(mgrCb::setValue);
        } else {
            mgrCb.getSelectionModel().select(0); // null -> "No manager"
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Name"), nameTf);
        grid.addRow(1, new Label("Email"), emailTf);
        grid.addRow(2, new Label("Department"), deptCb);
        grid.addRow(3, new Label("Manager"), mgrCb);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == okType) {
                Employee e = new Employee();
                e.setEmpName(nameTf.getText().trim());
                e.setEmpEmail(emailTf.getText().trim());
                e.setDepartment(deptCb.getValue());
                e.setManager(mgrCb.getValue()); // may be null (No manager)
                if (initial != null) e.setEmpId(initial.getEmpId());
                return e;
            }
            return null;
        });

        dialog.getDialogPane().setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 16;
        """);

        return dialog.showAndWait();
    }

    /* ---------------------- Helpers ---------------------- */

    private String toRelParams(Employee e) {
        StringBuilder sb = new StringBuilder();
        Long deptId = (e.getDepartment() != null) ? e.getDepartment().getDeptId() : null;
        Long mgrId  = (e.getManager() != null) ? e.getManager().getEmpId() : null;
        if (deptId != null || mgrId != null) {
            sb.append("?");
            boolean first = true;
            if (deptId != null) { sb.append("deptId=").append(deptId); first = false; }
            if (mgrId != null) { if (!first) sb.append("&"); sb.append("managerId=").append(mgrId); }
        }
        return sb.toString();
    }

    private Map<String, Object> simpleBody(Employee e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("empName", nz(e.getEmpName()));
        m.put("empEmail", nz(e.getEmpEmail()));
        return m;
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private void safe(Label status, Runnable r) {
        try { r.run(); }
        catch (Exception ex) {
            ex.printStackTrace();
            status.setText("Error: " + ex.getMessage());
            alert("Error: " + ex.getMessage());
        }
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null);
        return a.showAndWait().filter(bt -> bt == ButtonType.OK).isPresent();
    }

    // ---- inline style helpers ----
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
    private void styleInput(Control c) {
        c.setStyle("""
            -fx-background-radius: 12;
            -fx-border-radius: 12;
            -fx-padding: 8 10 8 10;
            -fx-background-color: #ffffff;
            -fx-border-color: #e2e8f0;
        """);
    }
    private void styleCombo(ComboBox<?> cb) { styleInput(cb); }
}
