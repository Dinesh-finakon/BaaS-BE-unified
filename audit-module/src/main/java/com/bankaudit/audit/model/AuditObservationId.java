package com.bankaudit.audit.model;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditObservationId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String auditObservationCode;
    private String auditPlanCode;
}
