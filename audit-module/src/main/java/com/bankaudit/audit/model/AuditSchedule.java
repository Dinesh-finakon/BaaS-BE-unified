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
@Table(name = "audit_schedule")
@IdClass(AuditScheduleId.class)
public class AuditSchedule implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "audit_plan_code")
    private String auditPlanCode;

    @Id
    @Column(name = "unit_code")
    private String unitCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "schedule_from_date")
    private Date scheduleFromDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "schedule_to_date")
    private Date scheduleToDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "actual_from_date")
    private Date actualFromDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "actual_to_date")
    private Date actualToDate;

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
