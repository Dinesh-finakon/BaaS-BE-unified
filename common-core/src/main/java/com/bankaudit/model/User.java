package com.bankaudit.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "user")
@IdClass(UserId.class)
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "unit_code")
    private String unitCode;

    @Column(name = "email_id")
    private String emailId;

    @Column(name = "password")
    private String password;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_date")
    private Date createdDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "current_login")
    private Date currentLogin;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_login")
    private Date lastLogin;

    @Column(name = "unsuccessful_attempts")
    private Integer unsuccessfulAttempts;

    @Column(name = "type_of_user")
    private String typeOfUser;

    @Column(name = "gender")
    private String gender;

    @Column(name = "salutation")
    private String salutation;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "short_name")
    private String shortName;

    @Column(name = "address1")
    private String address1;

    @Column(name = "address2")
    private String address2;

    @Column(name = "address3")
    private String address3;

    @Column(name = "city")
    private String city;

    @Column(name = "pincode")
    private Integer pincode;

    @Column(name = "district")
    private String district;

    @Column(name = "state")
    private String state;

    @Column(name = "country")
    private String country;

    @Column(name = "landline1")
    private String landline1;

    @Column(name = "landline2")
    private String landline2;

    @Column(name = "mobile1")
    private String mobile1;

    @Column(name = "mobile2")
    private String mobile2;

    @Column(name = "auth_rej_remarks")
    private String authRejRemarks;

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

    @Column(name = "grade")
    private String grade;

    @Column(name = "designation")
    private String designation;

    @Column(name = "department")
    private String department;

    @Transient
    private List<?> maintEntityAuditSubgroupMappings;

    @Transient
    private String userRoles;

    public User(User other) {
        this.legalEntityCode = other.legalEntityCode;
        this.userId = other.userId;
        this.unitCode = other.unitCode;
        this.emailId = other.emailId;
        this.password = other.password;
        this.createdDate = other.createdDate;
        this.currentLogin = other.currentLogin;
        this.lastLogin = other.lastLogin;
        this.unsuccessfulAttempts = other.unsuccessfulAttempts;
        this.typeOfUser = other.typeOfUser;
        this.gender = other.gender;
        this.salutation = other.salutation;
        this.firstName = other.firstName;
        this.middleName = other.middleName;
        this.lastName = other.lastName;
        this.shortName = other.shortName;
        this.address1 = other.address1;
        this.address2 = other.address2;
        this.address3 = other.address3;
        this.city = other.city;
        this.pincode = other.pincode;
        this.district = other.district;
        this.state = other.state;
        this.country = other.country;
        this.landline1 = other.landline1;
        this.landline2 = other.landline2;
        this.mobile1 = other.mobile1;
        this.mobile2 = other.mobile2;
        this.authRejRemarks = other.authRejRemarks;
        this.entityStatus = other.entityStatus;
        this.status = other.status;
        this.maker = other.maker;
        this.makerTimestamp = other.makerTimestamp;
        this.checker = other.checker;
        this.checkerTimestamp = other.checkerTimestamp;
        this.grade = other.grade;
        this.designation = other.designation;
        this.department = other.department;
        this.maintEntityAuditSubgroupMappings = other.maintEntityAuditSubgroupMappings;
        this.userRoles = other.userRoles;
    }
}
