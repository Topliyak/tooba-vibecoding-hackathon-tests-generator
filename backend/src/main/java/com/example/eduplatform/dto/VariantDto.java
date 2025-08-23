package com.example.eduplatform.dto;

import com.example.eduplatform.model.ChoiceVariant;

public class VariantDto {
    public Long id;
    public String title;
    public Boolean isCorrect;

    public static VariantDto fromEntity(ChoiceVariant v) {
        VariantDto dto = new VariantDto();
        dto.id = v.getId();
        dto.title = v.getTitle();
        dto.isCorrect = v.getIsCorrect();
        return dto;
    }
}