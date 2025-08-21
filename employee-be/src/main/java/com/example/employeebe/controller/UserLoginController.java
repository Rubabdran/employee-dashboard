package com.example.employeebe.controller;

import com.example.employeebe.entity.UserLogin;
import com.example.employeebe.service.UserLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserLoginController {
    private final UserLoginService service;

    @PostMapping public UserLogin create(@RequestBody UserLogin u){ return service.save(u); }
    @GetMapping  public List<UserLogin> all(){ return service.all(); }
    @GetMapping("/{id}") public UserLogin one(@PathVariable Long id){ return service.one(id); }
    @PutMapping("/{id}") public UserLogin update(@PathVariable Long id, @RequestBody UserLogin u){
        u.setUserId(id); return service.save(u);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){ service.delete(id); }

    // super-basic "login"
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body){
        boolean ok = service.login(body.get("userName"), body.get("password"));
        return Map.of("ok", ok);
    }
}
