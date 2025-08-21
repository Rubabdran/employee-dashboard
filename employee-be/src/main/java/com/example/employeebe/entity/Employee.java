package com.example.employeebe.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "emp_id")
    private Long empId;

    @Column(name = "emp_name", nullable = false)
    private String empName;

    @Column(name = "emp_email", nullable = false)
    private String empEmail;

    @ManyToOne
    @JoinColumn(name = "dept_id")      // FK to department.dept_id
    private Department department;

    @ManyToOne
    @JoinColumn(name = "mngr_id")      // self-join to employee.emp_id
    private Employee manager;
}

