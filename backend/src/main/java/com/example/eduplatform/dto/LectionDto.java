package com.example.eduplatform.dto;

import com.example.eduplatform.model.Lection;

import java.util.List;

public class LectionDto {
    public Long id;
    public String title;
    public String summary;
    public List<LectionFileDto> files;

    public static LectionDto fromEntity(Lection l) {
        LectionDto dto = new LectionDto();
        dto.id = l.getId();
        dto.title = l.getTitle();
        dto.summary = l.getSummary();
        dto.files = l.getFiles() == null ? List.of() : l.getFiles().stream()
                .map(LectionFileDto::fromEntity)
                .toList();
        return dto;
    }
}