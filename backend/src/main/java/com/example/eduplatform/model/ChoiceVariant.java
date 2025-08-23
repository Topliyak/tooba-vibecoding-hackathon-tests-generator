package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "choice_variant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ChoiceVariant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private QuestionWithChoiceVariant question;

    private String title;
    private Boolean isCorrect;
}
