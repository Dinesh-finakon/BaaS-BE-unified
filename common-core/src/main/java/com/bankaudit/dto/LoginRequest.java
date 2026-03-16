package com.bankaudit.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private Integer legalEntityCode;
    private String userId;
    private String password;
    private String domain;
}
