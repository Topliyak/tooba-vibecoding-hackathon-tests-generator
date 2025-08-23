package com.example.eduplatform.repository;

import com.example.eduplatform.model.Lection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LectionRepository extends JpaRepository<Lection, Long> {
    List<Lection> findByLector_Id(Long lectorId);
}
