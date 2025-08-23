package com.example.eduplatform.dto;

import com.example.eduplatform.model.QuestionWithChoiceVariant;

import java.util.List;

public class QuestionDto {
    public Long id;
    public String description;
    public Boolean onlyOneAnswer;
    public List<VariantDto> variants;

    public static QuestionDto fromEntity(QuestionWithChoiceVariant q) {
        QuestionDto dto = new QuestionDto();
        dto.id = q.getId();
        dto.description = q.getDescription();
        dto.onlyOneAnswer = q.getOnlyOneAnswer();
        dto.variants = q.getVariants() == null ? List.of() :
                q.getVariants().stream().map(VariantDto::fromEntity).toList();
        return dto;
    }
}