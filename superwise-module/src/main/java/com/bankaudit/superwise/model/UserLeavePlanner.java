package com.bankaudit.superwise.model;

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
@Table(name = "user_leave_planner")
@IdClass(UserLeavePlannerId.class)
public class UserLeavePlanner implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "user_id")
    private String userId;

    @Id
    @Temporal(TemporalType.DATE)
    @Column(name = "leave_date")
    private Date leaveDate;

    @Column(name = "leave_type")
    private String leaveType;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "entity_status")
    private String entityStatus;

    @Column(name = "status")
    private String status;

    @Column(name = "maker")
    private String maker;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "maker_timestamp")
    private Date makerTimestamp;
}
