package com.bankaudit.dto;

import lombok.Data;

@Data
public class TokenRefreshRequest {

    private String refreshToken;
    private Integer legalEntityCode;
}
