package com.bankaudit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bankaudit.model.MaintAuditGroup;
import com.bankaudit.model.MaintAuditGroupId;

@Repository
public interface MaintAuditGroupRepository extends JpaRepository<MaintAuditGroup, MaintAuditGroupId> {

    List<MaintAuditGroup> findByLegalEntityCode(Integer legalEntityCode);

    @Query("SELECT g FROM MaintAuditGroup g WHERE g.legalEntityCode = :legalEntityCode AND g.auditGroupCode = :groupCode")
    Optional<MaintAuditGroup> findByLegalEntityCodeAndGroupCode(
            @Param("legalEntityCode") Integer legalEntityCode,
            @Param("groupCode") String groupCode);
}
