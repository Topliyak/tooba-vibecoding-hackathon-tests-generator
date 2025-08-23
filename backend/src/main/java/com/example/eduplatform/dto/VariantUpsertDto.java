package com.example.eduplatform.dto;

public class VariantUpsertDto {
    public Long id;          // null => создать новый
    public String title;
    public Boolean isCorrect;
    public Boolean delete;   // true => удалить вариант
}