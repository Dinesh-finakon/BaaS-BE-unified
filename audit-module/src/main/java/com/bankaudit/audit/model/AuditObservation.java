package com.bankaudit.audit.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "audit_observation")
@IdClass(AuditObservationId.class)
public class AuditObservation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "audit_observation_code")
    private String auditObservationCode;

    @Id
    @Column(name = "audit_plan_code")
    private String auditPlanCode;

    @Column(name = "unit_code")
    private String unitCode;

    @Column(name = "observation_desc", columnDefinition = "TEXT")
    private String observationDesc;

    @Column(name = "observation_type")
    private String observationType;

    @Column(name = "severity")
    private String severity;

    @Column(name = "audit_group_code")
    private String auditGroupCode;

    @Column(name = "audit_subgroup_code")
    private String auditSubgroupCode;

    @Column(name = "process_code")
    private String processCode;

    @Column(name = "activity_code")
    private String activityCode;

    @Column(name = "finding_code")
    private String findingCode;

    @Column(name = "risk_category")
    private String riskCategory;

    @Column(name = "criticality")
    private String criticality;

    @Column(name = "compliance_status")
    private String complianceStatus;

    @Column(name = "response_status")
    private String responseStatus;

    @Column(name = "review_status")
    private String reviewStatus;

    @Column(name = "report_status")
    private String reportStatus;

    @Column(name = "entity_status")
    private String entityStatus;

    @Column(name = "status")
    private String status;

    @Column(name = "maker")
    private String maker;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "maker_timestamp")
    private Date makerTimestamp;

    @Column(name = "checker")
    private String checker;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "checker_timestamp")
    private Date checkerTimestamp;
}
