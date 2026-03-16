package com.bankaudit.superwise.model;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLeavePlannerId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer legalEntityCode;
    private String userId;
    private Date leaveDate;
}
