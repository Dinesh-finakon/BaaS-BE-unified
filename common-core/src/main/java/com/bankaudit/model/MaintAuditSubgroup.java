package com.bankaudit.model;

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
@Table(name = "maint_audit_subgroup")
@IdClass(MaintAuditSubgroupId.class)
public class MaintAuditSubgroup implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "audit_group_code")
    private String auditGroupCode;

    @Id
    @Column(name = "audit_sub_group_code")
    private String auditSubGroupCode;

    @Column(name = "audit_sub_group_name")
    private String auditSubGroupName;

    @Column(name = "audit_sub_group_desc")
    private String auditSubGroupDesc;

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
