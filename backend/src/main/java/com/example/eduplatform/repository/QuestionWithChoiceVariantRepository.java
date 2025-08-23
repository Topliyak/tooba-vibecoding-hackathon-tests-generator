package com.example.eduplatform.repository;

import com.example.eduplatform.model.QuestionWithChoiceVariant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionWithChoiceVariantRepository extends JpaRepository<QuestionWithChoiceVariant, Long> {
}