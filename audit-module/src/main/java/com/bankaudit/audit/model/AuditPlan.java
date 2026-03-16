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
@Table(name = "audit_plan")
@IdClass(AuditPlanId.class)
public class AuditPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "audit_plan_code")
    private String auditPlanCode;

    @Column(name = "audit_type_code")
    private String auditTypeCode;

    @Column(name = "unit_code")
    private String unitCode;

    @Column(name = "audit_year")
    private Integer auditYear;

    @Column(name = "audit_plan_desc")
    private String auditPlanDesc;

    @Temporal(TemporalType.DATE)
    @Column(name = "plan_from_date")
    private Date planFromDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "plan_to_date")
    private Date planToDate;

    @Column(name = "no_of_auditors")
    private Integer noOfAuditors;

    @Column(name = "audit_group_code")
    private String auditGroupCode;

    @Column(name = "audit_subgroup_code")
    private String auditSubgroupCode;

    @Column(name = "entity_status")
    private String entityStatus;

    @Column(name = "status")
    private String status;

    @Column(name = "auth_rej_remarks")
    private String authRejRemarks;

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
