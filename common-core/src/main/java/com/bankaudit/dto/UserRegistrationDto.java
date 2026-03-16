package com.bankaudit.dto;

import lombok.Data;

@Data
public class UserRegistrationDto {

    private Integer legalEntityCode;
    private String userId;
    private String unitCode;
    private String emailId;
    private String password;
    private String firstName;
    private String middleName;
    private String lastName;
    private String gender;
    private String salutation;
    private String designation;
    private String department;
    private String grade;
    private String typeOfUser;
    private String mobile1;
    private String mobile2;
    private String maker;
}
