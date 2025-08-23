package com.example.eduplatform.dto;

import com.example.eduplatform.model.LectionFile;

public class LectionFileDto {
    public Long id;
    public String fileUrl;

    public static LectionFileDto fromEntity(LectionFile f) {
        LectionFileDto dto = new LectionFileDto();
        dto.id = f.getId();
        dto.fileUrl = f.getFileUrl();
        return dto;
    }
}