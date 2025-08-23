package com.example.eduplatform.repository;

import com.example.eduplatform.model.LectorAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LectorAccountRepository extends JpaRepository<LectorAccount, Long> {
    Optional<LectorAccount> findByUsers_Id(Long userId);
}