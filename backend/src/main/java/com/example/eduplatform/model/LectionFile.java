package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lection_file")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LectionFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Связь с лекцией
    @ManyToOne
    @JoinColumn(name = "lection_id")
    private Lection lection;

    // Ссылка на папку/путь на диске (например, C:/data/lectures/123/)
    @Column(nullable = false)
    private String fileUrl;
}