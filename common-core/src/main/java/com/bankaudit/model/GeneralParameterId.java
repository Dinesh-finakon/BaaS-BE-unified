package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class GeneralParameterId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String paramCode;

    public GeneralParameterId() {
    }

    public GeneralParameterId(Integer legalEntityCode, String paramCode) {
        this.legalEntityCode = legalEntityCode;
        this.paramCode = paramCode;
    }

    public Integer getLegalEntityCode() {
        return legalEntityCode;
    }

    public void setLegalEntityCode(Integer legalEntityCode) {
        this.legalEntityCode = legalEntityCode;
    }

    public String getParamCode() {
        return paramCode;
    }

    public void setParamCode(String paramCode) {
        this.paramCode = paramCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GeneralParameterId that = (GeneralParameterId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(paramCode, that.paramCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, paramCode);
    }
}
