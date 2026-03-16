package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class MaintEntityId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String unitCode;

    public MaintEntityId() {
    }

    public MaintEntityId(Integer legalEntityCode, String unitCode) {
        this.legalEntityCode = legalEntityCode;
        this.unitCode = unitCode;
    }

    public Integer getLegalEntityCode() {
        return legalEntityCode;
    }

    public void setLegalEntityCode(Integer legalEntityCode) {
        this.legalEntityCode = legalEntityCode;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaintEntityId that = (MaintEntityId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(unitCode, that.unitCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, unitCode);
    }
}
