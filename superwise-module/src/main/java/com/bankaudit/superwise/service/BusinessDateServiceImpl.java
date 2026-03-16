package com.bankaudit.superwise.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bankaudit.superwise.dao.BusinessDateDao;
import com.bankaudit.superwise.model.BusinessDate;

@Service
@Transactional
public class BusinessDateServiceImpl implements BusinessDateService {

    private static final Logger logger = LoggerFactory.getLogger(BusinessDateServiceImpl.class);

    @Autowired
    private BusinessDateDao businessDateDao;

    @Override
    public BusinessDate getBusinessDate(Integer legalEntityCode) {
        return businessDateDao.getBusinessDate(legalEntityCode);
    }

    @Override
    public void updateBusinessDate(BusinessDate businessDate) {
        businessDateDao.update(businessDate);
        logger.info("Business date updated for legalEntityCode: {}", businessDate.getLegalEntityCode());
    }
}
