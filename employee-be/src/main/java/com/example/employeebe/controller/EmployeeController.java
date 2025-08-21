package com.example.employeebe.controller;


import com.example.employeebe.entity.Employee;
import com.example.employeebe.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;

    // Create/Update accepts simple query params for relations
    @PostMapping
    public Employee create(@RequestBody Employee e,
                           @RequestParam(required = false) Long deptId,
                           @RequestParam(required = false) Long managerId){
        return service.save(e, deptId, managerId);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id,
                           @RequestBody Employee e,
                           @RequestParam(required = false) Long deptId,
                           @RequestParam(required = false) Long managerId){
        e.setEmpId(id);
        return service.save(e, deptId, managerId);
    }

    @GetMapping public List<Employee> all(){ return service.all(); }
    @GetMapping("/{id}") public Employee one(@PathVariable Long id){ return service.one(id); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){ service.delete(id); }

    @GetMapping("/by-department/{deptId}") public List<Employee> byDept(@PathVariable Long deptId){ return service.byDept(deptId); }
    @GetMapping("/by-manager/{mngrId}") public List<Employee> byManager(@PathVariable Long mngrId){ return service.byManager(mngrId); }
}
