package com.example.employeefx;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true) // safety: ignore any extra fields
public class Employee {
    @JsonProperty("empId")
    private Long empId;

    @JsonProperty("empName")
    private String empName;

    @JsonProperty("empEmail")
    private String empEmail;

    @JsonProperty("department")
    private Department department;

    // NEW: match backend's self-join field to avoid UnrecognizedPropertyException
    @JsonProperty("manager")
    private Employee manager;

    // getters/setters
    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }

    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }

    public String getEmpEmail() { return empEmail; }
    public void setEmpEmail(String empEmail) { this.empEmail = empEmail; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public Employee getManager() { return manager; }
    public void setManager(Employee manager) { this.manager = manager; }
}
