package com.bankaudit.superwise.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "business_date")
public class BusinessDate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "business_date")
    private Date businessDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "previous_business_date")
    private Date previousBusinessDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "next_business_date")
    private Date nextBusinessDate;

    @Column(name = "is_holiday")
    private Boolean isHoliday;

    @Column(name = "entity_status")
    private String entityStatus;

    @Column(name = "status")
    private String status;
}
