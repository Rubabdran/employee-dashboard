package com.example.employeebe.service;

import com.example.employeebe.entity.UserLogin;
import com.example.employeebe.repository.UserLoginRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @RequiredArgsConstructor
public class UserLoginService {
    private final UserLoginRepository repo;

    public UserLogin save(UserLogin u){ return repo.save(u); }
    public List<UserLogin> all(){ return repo.findAll(); }
    public UserLogin one(Long id){ return repo.findById(id).orElse(null); }
    public void delete(Long id){ repo.deleteById(id); }

    // super simple "login" check
    public boolean login(String userName, String password){
        return repo.findByUserNameAndPassword(userName, password).isPresent();
    }
}
