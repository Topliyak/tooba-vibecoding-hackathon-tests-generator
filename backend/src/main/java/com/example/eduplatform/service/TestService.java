package com.example.eduplatform.service;

import com.example.eduplatform.dto.*;
import com.example.eduplatform.model.ChoiceVariant;
import com.example.eduplatform.model.LectorAccount;
import com.example.eduplatform.model.QuestionWithChoiceVariant;
import com.example.eduplatform.model.Test;
import com.example.eduplatform.repository.ChoiceVariantRepository;
import com.example.eduplatform.repository.QuestionWithChoiceVariantRepository;
import com.example.eduplatform.repository.TestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class TestService {

    private final TestRepository testRepository;
    private final QuestionWithChoiceVariantRepository questionRepository;
    private final ChoiceVariantRepository variantRepository;

    public TestService(TestRepository testRepository,
                       QuestionWithChoiceVariantRepository questionRepository,
                       ChoiceVariantRepository variantRepository) {
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.variantRepository = variantRepository;
    }

    public List<Test> getTestsByLector(Long lectorId) {
        return testRepository.findByLector_Id(lectorId);
    }

    public Test getTestById(Long id) {
        return testRepository.findById(id).orElse(null);
    }

    public Test createTestManual(LectorAccount lector, String title, List<QuestionCreateDto> questions) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        Test test = new Test();
        test.setTitle(title);
        test.setLector(lector);
        test = testRepository.save(test);

        if (questions != null) {
            for (QuestionCreateDto qdto : questions) {
                if (qdto == null || qdto.description == null || qdto.description.isBlank()
                        || qdto.variants == null || qdto.variants.size() < 2) {
                    throw new IllegalArgumentException("each question requires description and at least 2 variants");
                }
                long correctCount = qdto.variants.stream().filter(v -> Boolean.TRUE.equals(v.isCorrect)).count();
                if (Boolean.TRUE.equals(qdto.onlyOneAnswer)) {
                    if (correctCount != 1) {
                        throw new IllegalArgumentException("question marked onlyOneAnswer=true must have exactly one correct variant");
                    }
                } else {
                    if (correctCount == 0) {
                        throw new IllegalArgumentException("each question must have at least one correct variant");
                    }
                }

                QuestionWithChoiceVariant q = new QuestionWithChoiceVariant();
                q.setTest(test);
                q.setDescription(qdto.description);
                q.setOnlyOneAnswer(qdto.onlyOneAnswer);
                q = questionRepository.save(q);

                for (VariantCreateDto vdto : qdto.variants) {
                    ChoiceVariant v = new ChoiceVariant();
                    v.setQuestion(q);
                    v.setTitle(vdto.title);
                    v.setIsCorrect(Boolean.TRUE.equals(vdto.isCorrect));
                    variantRepository.save(v);
                    q.getVariants().add(v);
                }
            }
        }

        return test;
    }

    @Transactional
    public Test updateTest(Test test, TestUpdateRequest req) {
        if (req == null) return test;

        if (req.title != null && !req.title.isBlank()) {
            test.setTitle(req.title);
        }

        if (req.questions != null) {
            for (QuestionUpsertDto qdto : req.questions) {
                if (qdto == null) continue;

                if (qdto.id == null) {
                    if (Boolean.TRUE.equals(qdto.delete)) continue;
                    if (qdto.description == null || qdto.description.isBlank()) {
                        throw new IllegalArgumentException("new question requires description");
                    }
                    if (qdto.variants == null || qdto.variants.size() < 2) {
                        throw new IllegalArgumentException("new question requires at least 2 variants");
                    }
                    QuestionWithChoiceVariant q = new QuestionWithChoiceVariant();
                    q.setTest(test);
                    q.setDescription(qdto.description);
                    q.setOnlyOneAnswer(qdto.onlyOneAnswer != null ? qdto.onlyOneAnswer : Boolean.TRUE);
                    q = questionRepository.save(q);

                    int correct = 0;
                    for (VariantUpsertDto vdto : qdto.variants) {
                        if (vdto == null || Boolean.TRUE.equals(vdto.delete)) continue;
                        ChoiceVariant v = new ChoiceVariant();
                        v.setQuestion(q);
                        v.setTitle(vdto.title);
                        v.setIsCorrect(Boolean.TRUE.equals(vdto.isCorrect));
                        variantRepository.save(v);
                        q.getVariants().add(v);
                        if (Boolean.TRUE.equals(v.getIsCorrect())) correct++;
                    }
                    if (q.getVariants().size() < 2) {
                        throw new IllegalArgumentException("question must have at least 2 variants");
                    }
                    if (Boolean.TRUE.equals(q.getOnlyOneAnswer())) {
                        if (correct != 1) throw new IllegalArgumentException("onlyOneAnswer question must have exactly 1 correct variant");
                    } else {
                        if (correct == 0) throw new IllegalArgumentException("question must have at least 1 correct variant");
                    }
                    continue;
                }

                QuestionWithChoiceVariant existing = questionRepository.findById(qdto.id)
                        .orElseThrow(() -> new IllegalArgumentException("question not found: " + qdto.id));
                if (!Objects.equals(existing.getTest().getId(), test.getId())) {
                    throw new IllegalArgumentException("question does not belong to this test: " + qdto.id);
                }

                if (Boolean.TRUE.equals(qdto.delete)) {
                    questionRepository.delete(existing);
                    continue;
                }

                if (qdto.description != null && !qdto.description.isBlank()) {
                    existing.setDescription(qdto.description);
                }
                if (qdto.onlyOneAnswer != null) {
                    existing.setOnlyOneAnswer(qdto.onlyOneAnswer);
                }

                if (qdto.variants != null) {
                    for (VariantUpsertDto vdto : qdto.variants) {
                        if (vdto == null) continue;

                        if (vdto.id == null) {
                            if (Boolean.TRUE.equals(vdto.delete)) continue;
                            ChoiceVariant v = new ChoiceVariant();
                            v.setQuestion(existing);
                            v.setTitle(vdto.title);
                            v.setIsCorrect(Boolean.TRUE.equals(vdto.isCorrect));
                            variantRepository.save(v);
                            existing.getVariants().add(v);
                        } else {
                            ChoiceVariant var = existing.getVariants()
                                    .stream()
                                    .filter(x -> Objects.equals(x.getId(), vdto.id))
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalArgumentException("variant not found: " + vdto.id));

                            if (Boolean.TRUE.equals(vdto.delete)) {
                                existing.getVariants().remove(var);
                                variantRepository.delete(var);
                            } else {
                                if (vdto.title != null && !vdto.title.isBlank()) var.setTitle(vdto.title);
                                if (vdto.isCorrect != null) var.setIsCorrect(vdto.isCorrect);
                            }
                        }
                    }
                }

                int total = existing.getVariants() == null ? 0 : existing.getVariants().size();
                if (total < 2) throw new IllegalArgumentException("question " + existing.getId() + " must have at least 2 variants");
                long correct = existing.getVariants().stream().filter(v -> Boolean.TRUE.equals(v.getIsCorrect())).count();
                if (Boolean.TRUE.equals(existing.getOnlyOneAnswer())) {
                    if (correct != 1) throw new IllegalArgumentException("question " + existing.getId() + " must have exactly 1 correct variant");
                } else {
                    if (correct == 0) throw new IllegalArgumentException("question " + existing.getId() + " must have at least 1 correct variant");
                }
            }
        }

        return test;
    }

    public void deleteTest(Test test) {
        testRepository.delete(test);
    }
}