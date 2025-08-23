package com.example.eduplatform.dto;

import java.util.List;

public class QuestionUpsertDto {
    public Long id;                // null => создать новый
    public String description;
    public Boolean onlyOneAnswer;  // если null — оставим как есть (для существующего)
    public Boolean delete;         // true => удалить вопрос
    public List<VariantUpsertDto> variants; // null => не трогаем варианты
}