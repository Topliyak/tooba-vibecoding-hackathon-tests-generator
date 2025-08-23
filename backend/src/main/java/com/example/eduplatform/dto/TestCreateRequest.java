package com.example.eduplatform.dto;

import java.util.List;

public class TestCreateRequest {
    public String title;

    // Если true — вопросы сгенерируются заглушкой YandexGPT
    public Boolean generate;

    // Опционально: id лекции, чтобы взять контекст при генерации
    public Long lectureId;

    // Для ручного создания
    public List<QuestionCreateDto> questions;
}