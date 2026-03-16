package com.bankaudit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bankaudit.model.MaintEntity;
import com.bankaudit.model.MaintEntityId;

@Repository
public interface MaintEntityRepository extends JpaRepository<MaintEntity, MaintEntityId> {

    Optional<MaintEntity> findByLegalEntityCodeAndUnitCode(Integer legalEntityCode, String unitCode);

    List<MaintEntity> findByLegalEntityCode(Integer legalEntityCode);
}
