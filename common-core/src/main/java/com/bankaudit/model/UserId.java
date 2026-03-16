package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class UserId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String userId;

    public UserId() {
    }

    public UserId(Integer legalEntityCode, String userId) {
        this.legalEntityCode = legalEntityCode;
        this.userId = userId;
    }

    public Integer getLegalEntityCode() {
        return legalEntityCode;
    }

    public void setLegalEntityCode(Integer legalEntityCode) {
        this.legalEntityCode = legalEntityCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserId that = (UserId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, userId);
    }
}
