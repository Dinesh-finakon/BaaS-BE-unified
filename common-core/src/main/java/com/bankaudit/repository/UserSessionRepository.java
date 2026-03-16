package com.bankaudit.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bankaudit.model.UserSession;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByLegalEntityCodeAndUserIdAndActiveTrue(Integer legalEntityCode, String userId);

    void deleteByLegalEntityCodeAndUserId(Integer legalEntityCode, String userId);
}
