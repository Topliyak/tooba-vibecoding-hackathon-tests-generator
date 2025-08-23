package com.example.eduplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "question_answer")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class QuestionAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private TestSession session;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private QuestionWithChoiceVariant question;

    @ManyToOne
    @JoinColumn(name = "answer_id")
    private ChoiceVariant answer;
}
