package com.bankaudit.superwise.service;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bankaudit.superwise.dao.MaintHealthIndexDao;
import com.bankaudit.superwise.model.MaintHealthIndex;
import com.bankaudit.superwise.model.MaintHealthIndexId;

@Service
@Transactional
public class MaintHealthIndexServiceImpl implements MaintHealthIndexService {

    private static final Logger logger = LoggerFactory.getLogger(MaintHealthIndexServiceImpl.class);

    @Autowired
    private MaintHealthIndexDao maintHealthIndexDao;

    @Override
    public void create(MaintHealthIndex maintHealthIndex) {
        maintHealthIndex.setMakerTimestamp(new Date());
        maintHealthIndexDao.save(maintHealthIndex);
    }

    @Override
    public void update(MaintHealthIndex maintHealthIndex) {
        maintHealthIndex.setMakerTimestamp(new Date());
        maintHealthIndexDao.update(maintHealthIndex);
    }

    @Override
    public List<MaintHealthIndex> getAll(Integer legalEntityCode) {
        return maintHealthIndexDao.getAll(legalEntityCode);
    }

    @Override
    public MaintHealthIndex getByCode(Integer legalEntityCode, String code) {
        return maintHealthIndexDao.getByCode(legalEntityCode, code);
    }

    @Override
    public void delete(Integer legalEntityCode, String code, String makerId) {
        MaintHealthIndex entity = maintHealthIndexDao.getByCode(legalEntityCode, code);
        if (entity != null) {
            maintHealthIndexDao.delete(entity);
            logger.info("MaintHealthIndex deleted by maker: {}", makerId);
        }
    }
}
