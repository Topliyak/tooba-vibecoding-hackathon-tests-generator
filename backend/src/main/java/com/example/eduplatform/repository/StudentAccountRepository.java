package com.example.eduplatform.repository;

import com.example.eduplatform.model.StudentAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentAccountRepository extends JpaRepository<StudentAccount, Long> {
    Optional<StudentAccount> findByUsers_Id(Long userId);
}