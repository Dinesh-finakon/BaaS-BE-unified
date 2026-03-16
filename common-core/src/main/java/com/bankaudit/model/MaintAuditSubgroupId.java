package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class MaintAuditSubgroupId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String auditGroupCode;
    private String auditSubGroupCode;

    public MaintAuditSubgroupId() {
    }

    public MaintAuditSubgroupId(Integer legalEntityCode, String auditGroupCode, String auditSubGroupCode) {
        this.legalEntityCode = legalEntityCode;
        this.auditGroupCode = auditGroupCode;
        this.auditSubGroupCode = auditSubGroupCode;
    }

    public Integer getLegalEntityCode() {
        return legalEntityCode;
    }

    public void setLegalEntityCode(Integer legalEntityCode) {
        this.legalEntityCode = legalEntityCode;
    }

    public String getAuditGroupCode() {
        return auditGroupCode;
    }

    public void setAuditGroupCode(String auditGroupCode) {
        this.auditGroupCode = auditGroupCode;
    }

    public String getAuditSubGroupCode() {
        return auditSubGroupCode;
    }

    public void setAuditSubGroupCode(String auditSubGroupCode) {
        this.auditSubGroupCode = auditSubGroupCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaintAuditSubgroupId that = (MaintAuditSubgroupId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(auditGroupCode, that.auditGroupCode) &&
                Objects.equals(auditSubGroupCode, that.auditSubGroupCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, auditGroupCode, auditSubGroupCode);
    }
}
