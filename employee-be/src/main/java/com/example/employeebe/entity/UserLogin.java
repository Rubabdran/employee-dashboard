package com.example.employeebe.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_login")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserLogin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name", nullable = false, unique = true)
    private String userName;

    @Column(name = "password", nullable = false)
    private String password; // (plain for simplicity; not for production)
}


