package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lection")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Lection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "lector_id")
    private LectorAccount lector;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @OneToMany(mappedBy = "lection", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LectionFile> files = new ArrayList<>();
}

