package com.example.eduplatform.service;

import com.example.eduplatform.model.Lection;
import com.example.eduplatform.model.LectorAccount;
import com.example.eduplatform.repository.LectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LectionService {

    private final LectionRepository lectionRepository;

    public LectionService(LectionRepository lectionRepository) {
        this.lectionRepository = lectionRepository;
    }

    public List<Lection> getLectionsByLector(Long lectorId) {
        return lectionRepository.findByLector_Id(lectorId);
    }

    public Lection createLection(LectorAccount lector, String title, String summary) {
        Lection l = new Lection();
        l.setLector(lector);
        l.setTitle(title);
        l.setSummary(summary);
        return lectionRepository.save(l);
    }

    public Lection getLectionById(Long id) {
        return lectionRepository.findById(id).orElse(null);
    }

    public Lection updateLection(Lection lection, String title, String summary) {
        if (title != null && !title.isBlank()) {
            lection.setTitle(title);
        }
        // summary может быть null — позволяем очистить
        if (summary != null || (summary == null)) {
            lection.setSummary(summary);
        }
        return lectionRepository.save(lection);
    }
}