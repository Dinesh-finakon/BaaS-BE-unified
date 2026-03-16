package com.bankaudit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bankaudit.model.User;
import com.bankaudit.model.UserId;

@Repository
public interface UserRepository extends JpaRepository<User, UserId> {

    Optional<User> findByLegalEntityCodeAndUserId(Integer legalEntityCode, String userId);

    @Query(value = "SELECT * FROM user WHERE legal_entity_code = :legalEntityCode " +
            "AND user_id = :userId AND password = SHA2(:password, 256) " +
            "AND status IN ('Active', 'A')", nativeQuery = true)
    User findByLoginCredentials(@Param("legalEntityCode") Integer legalEntityCode,
                                @Param("userId") String userId,
                                @Param("password") String password);

    List<User> findAllByLegalEntityCode(Integer legalEntityCode);

    List<User> findByLegalEntityCodeAndStatus(Integer legalEntityCode, String status);
}
