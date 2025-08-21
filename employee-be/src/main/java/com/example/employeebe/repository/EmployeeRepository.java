package com.example.employeebe.repository;

import com.example.employeebe.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartment_DeptId(Long deptId);
    List<Employee> findByManager_EmpId(Long managerId);
}

