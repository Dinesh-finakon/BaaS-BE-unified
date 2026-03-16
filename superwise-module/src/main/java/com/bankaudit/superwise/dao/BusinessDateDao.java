package com.bankaudit.superwise.dao;

import com.bankaudit.superwise.model.BusinessDate;

public interface BusinessDateDao {

    BusinessDate getBusinessDate(Integer legalEntityCode);

    void update(BusinessDate businessDate);
}
