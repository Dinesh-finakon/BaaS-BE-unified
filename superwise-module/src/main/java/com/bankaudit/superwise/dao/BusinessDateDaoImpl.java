package com.bankaudit.superwise.dao;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bankaudit.dao.AbstractDao;
import com.bankaudit.superwise.model.BusinessDate;

@Repository
@Transactional
public class BusinessDateDaoImpl extends AbstractDao implements BusinessDateDao {

    @Override
    public BusinessDate getBusinessDate(Integer legalEntityCode) {
        return get(BusinessDate.class, legalEntityCode);
    }

    @Override
    public void update(BusinessDate businessDate) {
        super.update(businessDate);
    }
}
