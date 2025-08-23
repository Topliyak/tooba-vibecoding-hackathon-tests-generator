package com.example.eduplatform.dto;

import java.util.List;

public class QuestionCreateDto {
    public String description;
    public Boolean onlyOneAnswer; // если true — должен быть ровно 1 правильный вариант
    public List<VariantCreateDto> variants;
}