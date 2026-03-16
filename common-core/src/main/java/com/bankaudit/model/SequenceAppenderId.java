package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class SequenceAppenderId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String sequenceCode;

    public SequenceAppenderId() {
    }

    public SequenceAppenderId(Integer legalEntityCode, String sequenceCode) {
        this.legalEntityCode = legalEntityCode;
        this.sequenceCode = sequenceCode;
    }

    public Integer getLegalEntityCode() {
        return legalEntityCode;
    }

    public void setLegalEntityCode(Integer legalEntityCode) {
        this.legalEntityCode = legalEntityCode;
    }

    public String getSequenceCode() {
        return sequenceCode;
    }

    public void setSequenceCode(String sequenceCode) {
        this.sequenceCode = sequenceCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SequenceAppenderId that = (SequenceAppenderId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(sequenceCode, that.sequenceCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, sequenceCode);
    }
}
