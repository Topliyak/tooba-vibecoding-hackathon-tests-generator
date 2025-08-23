package com.example.eduplatform.dto;

import java.util.List;

public class TestUpdateRequest {
    public String title; // если задан — обновим заголовок
    public List<QuestionUpsertDto> questions; // операции по вопросам/вариантам
}