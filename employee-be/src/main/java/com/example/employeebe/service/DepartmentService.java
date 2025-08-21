package com.example.employeebe.service;

import com.example.employeebe.entity.Department;
import com.example.employeebe.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository repo;
    public Department save(Department d) { return repo.save(d); }
    public List<Department> all() { return repo.findAll(); }
    public Department one(Long id){ return repo.findById(id).orElse(null); }
    public void delete(Long id){ repo.deleteById(id); }
}
