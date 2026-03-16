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
@Table(name = "maint_entity")
@IdClass(MaintEntityId.class)
public class MaintEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "unit_code")
    private String unitCode;

    @Column(name = "unit_name")
    private String unitName;

    @Column(name = "level_code")
    private String levelCode;

    @Column(name = "parent_unit_code")
    private String parentUnitCode;

    @Column(name = "unit_type")
    private String unitType;

    @Column(name = "classification")
    private String classification;

    @Column(name = "type_of_entity")
    private String typeOfEntity;

    @Temporal(TemporalType.DATE)
    @Column(name = "unit_open_date")
    private Date unitOpenDate;

    @Column(name = "unit_head_user")
    private String unitHeadUser;

    @Temporal(TemporalType.DATE)
    @Column(name = "unit_head_inception_date")
    private Date unitHeadInceptionDate;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "address1")
    private String address1;

    @Column(name = "address2")
    private String address2;

    @Column(name = "address3")
    private String address3;

    @Column(name = "city")
    private String city;

    @Column(name = "district")
    private String district;

    @Column(name = "state")
    private String state;

    @Column(name = "country")
    private String country;

    @Column(name = "pincode")
    private String pincode;

    @Column(name = "landline1")
    private String landline1;

    @Column(name = "landline2")
    private String landline2;

    @Column(name = "mobile1")
    private String mobile1;

    @Column(name = "mobile2")
    private String mobile2;

    @Column(name = "mail_id")
    private String mailId;

    @Column(name = "u_criticality")
    private String uCriticality;

    @Column(name = "weekly_holiday")
    private String weeklyHoliday;

    @Column(name = "fortnightly_holiday")
    private String fortnightlyHoliday;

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
