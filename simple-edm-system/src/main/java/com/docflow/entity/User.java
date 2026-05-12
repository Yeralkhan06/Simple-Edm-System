package com.docflow.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users") // "user" — зарезервированное слово в Postgres
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;
    private String password;
    private String role;
}
