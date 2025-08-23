package com.example.eduplatform.dto;

import com.example.eduplatform.model.Test;

public class TestDto {
    public Long id;
    public String title;
    public Integer questionsCount;

    public static TestDto fromEntity(Test t) {
        TestDto dto = new TestDto();
        dto.id = t.getId();
        dto.title = t.getTitle();
        dto.questionsCount = (t.getQuestions() == null) ? 0 : t.getQuestions().size();
        return dto;
    }
}