package com.example.employeebe.service;

import com.example.employeebe.entity.Department;
import com.example.employeebe.entity.Employee;
import com.example.employeebe.repository.DepartmentRepository;
import com.example.employeebe.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository empRepo;
    private final DepartmentRepository deptRepo;

    public Employee save(Employee e, Long deptId, Long managerId){
        if (deptId != null) {
            Department d = deptRepo.findById(deptId).orElse(null);
            e.setDepartment(d);
        }
        if (managerId != null) {
            Employee m = empRepo.findById(managerId).orElse(null);
            e.setManager(m);
        }
        return empRepo.save(e);
    }
    public List<Employee> all(){ return empRepo.findAll(); }
    public Employee one(Long id){ return empRepo.findById(id).orElse(null); }
    public void delete(Long id){ empRepo.deleteById(id); }
    public List<Employee> byDept(Long deptId){ return empRepo.findByDepartment_DeptId(deptId); }
    public List<Employee> byManager(Long mngrId){ return empRepo.findByManager_EmpId(mngrId); }
}
