package com.bankaudit.dto;

import lombok.Data;

@Data
public class ChangePasswordDto {

    private Integer legalEntityCode;
    private String userId;
    private String oldPassword;
    private String newPassword;
}
