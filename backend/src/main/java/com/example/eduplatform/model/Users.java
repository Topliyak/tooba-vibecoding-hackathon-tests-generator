package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String passwordHash;

    @OneToOne(mappedBy = "users", cascade = CascadeType.ALL)
    private StudentAccount studentAccount;

    @OneToOne(mappedBy = "users", cascade = CascadeType.ALL)
    private LectorAccount lectorAccount;
}
