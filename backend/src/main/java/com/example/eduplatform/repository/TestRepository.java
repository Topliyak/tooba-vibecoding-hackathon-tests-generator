package com.example.eduplatform.repository;

import com.example.eduplatform.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestRepository extends JpaRepository<Test, Long> {
    List<Test> findByLector_Id(Long lectorId);
}