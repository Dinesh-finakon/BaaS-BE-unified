package com.bankaudit.superwise.service;

import com.bankaudit.superwise.model.BusinessDate;

public interface BusinessDateService {

    BusinessDate getBusinessDate(Integer legalEntityCode);

    void updateBusinessDate(BusinessDate businessDate);
}
