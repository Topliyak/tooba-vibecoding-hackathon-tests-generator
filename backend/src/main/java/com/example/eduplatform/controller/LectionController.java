package com.example.eduplatform.controller;

import com.example.eduplatform.model.Lection;
import com.example.eduplatform.service.LectionService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/lections")
public class LectionController {

    private final LectionService lectionService;

    public LectionController(LectionService lectionService) {
        this.lectionService = lectionService;
    }

    @GetMapping
    public List<Lection> getLections(Principal principal) {
        // Допустим, мы достаем id лектора из Principal или SecurityContext
        // Здесь просто пример, как будто у нас есть метод получения id
        Long lectorId = Long.parseLong(principal.getName());
        return lectionService.getLectionsByLector(lectorId);
    }
}
