package com.bankaudit.model;

import java.io.Serializable;
import java.util.Objects;

public class UserRoleMappingId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String userId;
    private String ugRoleCode;

    public UserRoleMappingId() {
    }

    public UserRoleMappingId(Integer legalEntityCode, String userId, String ugRoleCode) {
        this.legalEntityCode = legalEntityCode;
        this.userId = userId;
        this.ugRoleCode = ugRoleCode;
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

    public String getUgRoleCode() {
        return ugRoleCode;
    }

    public void setUgRoleCode(String ugRoleCode) {
        this.ugRoleCode = ugRoleCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserRoleMappingId that = (UserRoleMappingId) o;
        return Objects.equals(legalEntityCode, that.legalEntityCode) &&
                Objects.equals(userId, that.userId) &&
                Objects.equals(ugRoleCode, that.ugRoleCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalEntityCode, userId, ugRoleCode);
    }
}
