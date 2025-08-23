package com.example.eduplatform.controller;

import com.example.eduplatform.dto.*;
import com.example.eduplatform.model.LectorAccount;
import com.example.eduplatform.model.Lection;
import com.example.eduplatform.model.LectionFile;
import com.example.eduplatform.model.Test;
import com.example.eduplatform.repository.LectorAccountRepository;
import com.example.eduplatform.repository.LectionFileRepository;
import com.example.eduplatform.service.LectionService;
import com.example.eduplatform.service.TestService;
import com.example.eduplatform.service.YandexGptStubService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lecturer")
@CrossOrigin(origins = "*")
public class LecturerController {

    private final LectorAccountRepository lectorAccountRepository;
    private final LectionService lectionService;
    private final LectionFileRepository lectionFileRepository;
    private final YandexGptStubService yandexGptStubService;
    private final TestService testService;

    public LecturerController(LectorAccountRepository lectorAccountRepository,
                              LectionService lectionService,
                              LectionFileRepository lectionFileRepository,
                              YandexGptStubService yandexGptStubService,
                              TestService testService) {
        this.lectorAccountRepository = lectorAccountRepository;
        this.lectionService = lectionService;
        this.lectionFileRepository = lectionFileRepository;
        this.yandexGptStubService = yandexGptStubService;
        this.testService = testService;
    }

    // ===== Lectures =====

    @GetMapping("/lectures")
    public ResponseEntity<?> getLectures() {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId)
                .orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        List<LectionDto> result = lectionService.getLectionsByLector(lector.getId())
                .stream()
                .map(LectionDto::fromEntity)
                .toList();

        return ResponseEntity.ok(result);
    }

    @PostMapping("/lectures")
    public ResponseEntity<?> createLecture(@RequestBody Map<String, String> body) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId)
                .orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        String title = body.get("title");
        String summary = body.get("summary");

        if (title == null || title.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "title is required"));
        }

        var saved = lectionService.createLection(lector, title, summary);
        return ResponseEntity.status(201).body(LectionDto.fromEntity(saved));
    }

    @GetMapping("/lectures/{id}")
    public ResponseEntity<?> getLectureById(@PathVariable Long id) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId)
                .orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        var lection = lectionService.getLectionById(id);
        if (lection == null || lection.getLector() == null || !lection.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Lecture not found"));
        }

        return ResponseEntity.ok(LectionDto.fromEntity(lection));
    }

    @PutMapping("/lectures/{id}")
    public ResponseEntity<?> updateLecture(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId)
                .orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        var lection = lectionService.getLectionById(id);
        if (lection == null || lection.getLector() == null || !lection.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Lecture not found"));
        }

        String title = body.get("title");
        String summary = body.get("summary");

        var updated = lectionService.updateLection(lection, title, summary);
        return ResponseEntity.ok(LectionDto.fromEntity(updated));
    }

    @PostMapping(path = "/lectures/{id}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadLectureFile(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        var lection = lectionService.getLectionById(id);
        if (lection == null || lection.getLector() == null || !lection.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Lecture not found"));
        }

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "file is required"));
        }

        try {
            Path uploadDir = Paths.get("uploads", "lectures", String.valueOf(id));
            Files.createDirectories(uploadDir);

            String original = file.getOriginalFilename();
            String safeName = (original == null || original.isBlank()) ? "file"
                    : original.replaceAll("[^a-zA-Z0-9._-]", "_");
            String finalName = System.currentTimeMillis() + "_" + safeName;

            Path target = uploadDir.resolve(finalName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = "uploads/lectures/" + id + "/" + finalName;

            LectionFile lf = new LectionFile();
            lf.setLection(lection);
            lf.setFileUrl(relativePath);
            lectionFileRepository.save(lf);

            LectionFileDto dto = LectionFileDto.fromEntity(lf);
            return ResponseEntity.status(201).body(dto);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "File upload failed"));
        }
    }

    @PostMapping("/lectures/{id}/generate-summary")
    public ResponseEntity<?> generateSummary(@PathVariable Long id) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId)
                .orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        var lection = lectionService.getLectionById(id);
        if (lection == null || lection.getLector() == null || !lection.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Lecture not found"));
        }

        String transcript = yandexGptStubService.transcribeLecture(lection);
        String summary = yandexGptStubService.buildSummaryFromTranscript(transcript);

        var updated = lectionService.updateLection(lection, null, summary);
        return ResponseEntity.ok(LectionDto.fromEntity(updated));
    }

    // ===== Tests =====

    @GetMapping("/tests")
    public ResponseEntity<?> getTests() {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        var result = testService.getTestsByLector(lector.getId())
                .stream()
                .map(TestDto::fromEntity)
                .toList();

        return ResponseEntity.ok(result);
    }

    @PostMapping("/tests")
    public ResponseEntity<?> createTest(@RequestBody TestCreateRequest req) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        if (req == null || req.title == null || req.title.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "title is required"));
        }

        List<QuestionCreateDto> questions = req.questions;
        if (Boolean.TRUE.equals(req.generate)) {
            Lection ctx = null;
            if (req.lectureId != null) {
                ctx = lectionService.getLectionById(req.lectureId);
            }
            questions = yandexGptStubService.generateTestQuestions(req.title, ctx);
        } else {
            if (questions == null || questions.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "questions are required for manual creation"));
            }
        }

        try {
            var saved = testService.createTestManual(lector, req.title, questions);
            return ResponseEntity.status(201).body(TestDto.fromEntity(saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create test"));
        }
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<?> getTestDetails(@PathVariable Long id) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        Test test = testService.getTestById(id);
        if (test == null || test.getLector() == null || !test.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Test not found"));
        }

        return ResponseEntity.ok(TestDetailsDto.fromEntity(test));
    }

    @PutMapping("/tests/{id}")
    public ResponseEntity<?> updateTest(@PathVariable Long id, @RequestBody TestUpdateRequest req) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        Test test = testService.getTestById(id);
        if (test == null || test.getLector() == null || !test.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Test not found"));
        }

        try {
            var updated = testService.updateTest(test, req);
            return ResponseEntity.ok(TestDetailsDto.fromEntity(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to update test"));
        }
    }

    // DELETE /api/lecturer/tests/{id} — удалить тест
    @DeleteMapping("/tests/{id}")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        Long userId = currentUserId();
        LectorAccount lector = lectorAccountRepository.findByUsers_Id(userId).orElse(null);
        if (lector == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Not a lecturer"));
        }

        Test test = testService.getTestById(id);
        if (test == null || test.getLector() == null || !test.getLector().getId().equals(lector.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Test not found"));
        }

        testService.deleteTest(test);
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth == null ? null : auth.getDetails();
        if (details instanceof Long l) return l;
        if (details instanceof Integer i) return i.longValue();
        if (details != null) {
            try { return Long.valueOf(details.toString()); } catch (Exception ignored) {}
        }
        return null;
    }
}