package com.example.eduplatform.service;

import com.example.eduplatform.dto.QuestionCreateDto;
import com.example.eduplatform.dto.VariantCreateDto;
import com.example.eduplatform.model.Lection;
import com.example.eduplatform.model.LectionFile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class YandexGptStubService {

    public String transcribeLecture(Lection lection) {
        String audioRef = findAudioRef(lection.getFiles());
        String title = lection.getTitle() == null ? "Без названия" : lection.getTitle();
        return """
                [Транскрипция лекции]
                Заголовок: %s
                Источник аудио: %s
                Содержимое:
                В этой лекции рассматриваются основные понятия темы "%s", приводятся примеры и ключевые идеи.
                """.formatted(title, audioRef, title);
    }

    public String buildSummaryFromTranscript(String transcript) {
        return """
                === КОНСПЕКТ ЛЕКЦИИ ===

                Краткое содержание:
                - Определены базовые термины и ключевые идеи.
                - Рассмотрены примеры применения на практике.
                - Выделены наиболее важные выводы.

                Основные тезисы:
                1) Термины и определения.
                2) Примеры использования и разбор кейсов.
                3) Рекомендации и best practices.

                Исходная транскрипция (фрагмент):
                %s

                Итог:
                Данный конспект поможет быстро повторить содержание лекции, выделяя главное без лишних деталей.
                """.formatted(firstLines(transcript, 8));
    }

    // Генерация вопросов/вариантов для теста (заглушка) под ваши поля
    public List<QuestionCreateDto> generateTestQuestions(String title, Lection contextLecture) {
        String topic = (title != null && !title.isBlank()) ? title
                : (contextLecture != null && contextLecture.getTitle() != null ? contextLecture.getTitle() : "Тема лекции");

        List<QuestionCreateDto> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            QuestionCreateDto q = new QuestionCreateDto();
            q.description = "Вопрос " + i + " по теме: " + topic;
            q.onlyOneAnswer = true;

            List<VariantCreateDto> vars = new ArrayList<>();
            for (int v = 1; v <= 4; v++) {
                VariantCreateDto var = new VariantCreateDto();
                var.title = "Вариант " + v;
                var.isCorrect = (v == 1); // первый — правильный
                vars.add(var);
            }
            q.variants = vars;
            result.add(q);
        }
        return result;
    }

    private String findAudioRef(List<LectionFile> files) {
        if (files == null || files.isEmpty()) return "не найдено (используем текст лекции/заголовок)";
        return files.stream()
                .map(LectionFile::getFileUrl)
                .filter(p -> p != null && p.toLowerCase().matches(".*\\.(mp3|wav|m4a|ogg)$"))
                .findFirst()
                .orElse(files.get(0).getFileUrl());
    }

    private String firstLines(String text, int maxLines) {
        if (text == null) return "";
        String[] lines = text.split("\\R");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(lines.length, maxLines); i++) {
            sb.append(lines[i]).append(System.lineSeparator());
        }
        return sb.toString().trim();
    }
}