package com.bankaudit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bankaudit.model.GeneralParameter;
import com.bankaudit.model.GeneralParameterId;

@Repository
public interface GeneralParameterRepository extends JpaRepository<GeneralParameter, GeneralParameterId> {

    List<GeneralParameter> findByLegalEntityCode(Integer legalEntityCode);

    @Query("SELECT g FROM GeneralParameter g WHERE g.legalEntityCode = :legalEntityCode AND g.paramCode = :parameterCode")
    Optional<GeneralParameter> findByLegalEntityCodeAndParameterCode(
            @Param("legalEntityCode") Integer legalEntityCode,
            @Param("parameterCode") String parameterCode);
}
