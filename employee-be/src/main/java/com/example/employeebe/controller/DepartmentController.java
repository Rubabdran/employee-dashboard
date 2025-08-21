package com.example.employeebe.controller;



import com.example.employeebe.entity.Department;
import com.example.employeebe.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService service;

    @PostMapping public Department create(@RequestBody Department d){ return service.save(d); }
    @GetMapping  public List<Department> all(){ return service.all(); }
    @GetMapping("/{id}") public Department one(@PathVariable Long id){ return service.one(id); }
    @PutMapping("/{id}") public Department update(@PathVariable Long id, @RequestBody Department d){
        d.setDeptId(id); return service.save(d);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){ service.delete(id); }
}

