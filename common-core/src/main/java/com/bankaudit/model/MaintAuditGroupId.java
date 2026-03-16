package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class MaintAuditGroupId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String auditGroupCode;

    public MaintAuditGroupId() {
    }

    public MaintAuditGroupId(Integer legalEntityCode, String auditGroupCode) {
        this.legalEntityCode = legalEntityCode;
        this.auditGroupCode = auditGroupCode;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaintAuditGroupId that = (MaintAuditGroupId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(auditGroupCode, that.auditGroupCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, auditGroupCode);
    }
}
