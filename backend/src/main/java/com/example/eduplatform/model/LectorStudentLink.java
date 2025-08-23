package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "lector_student_link")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LectorStudentLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "lector_id")
    private LectorAccount lector;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentAccount student;
}
