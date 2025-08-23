package com.example.eduplatform.dto;

import com.example.eduplatform.model.Test;

import java.util.List;

public class TestDetailsDto {
    public Long id;
    public String title;
    public Integer questionsCount;
    public List<QuestionDto> questions;

    public static TestDetailsDto fromEntity(Test t) {
        TestDetailsDto dto = new TestDetailsDto();
        dto.id = t.getId();
        dto.title = t.getTitle();
        dto.questions = t.getQuestions() == null ? List.of() :
                t.getQuestions().stream().map(QuestionDto::fromEntity).toList();
        dto.questionsCount = dto.questions.size();
        return dto;
    }
}