package com.bankaudit.service;

import com.bankaudit.dao.MaintEntityDao;
import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.model.MaintEntity;
import com.bankaudit.repository.MaintEntityRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class MaintEntityServiceImpl implements MaintEntityService {

    private static final Logger logger = LoggerFactory.getLogger(MaintEntityServiceImpl.class);

    @Autowired
    private MaintEntityRepository maintEntityRepository;

    @Autowired
    private MaintEntityDao maintEntityDao;

    @Override
    public ServiceStatus create(MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            maintEntity.setMakerTimestamp(new Date());
            maintEntity.setStatus("P");
            maintEntityRepository.save(maintEntity);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Entity created successfully");
            serviceStatus.setResult(maintEntity);
        } catch (Exception e) {
            logger.error("Error creating entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error creating entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus update(MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintEntity> existing = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    maintEntity.getLegalEntityCode(), maintEntity.getUnitCode());
            if (existing.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Entity not found");
                return serviceStatus;
            }

            MaintEntity dbEntity = existing.get();
            dbEntity.setUnitName(maintEntity.getUnitName());
            dbEntity.setAddress1(maintEntity.getAddress1());
            dbEntity.setMakerTimestamp(new Date());
            dbEntity.setMaker(maintEntity.getMaker());
            maintEntityRepository.save(dbEntity);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Entity updated successfully");
            serviceStatus.setResult(dbEntity);
        } catch (Exception e) {
            logger.error("Error updating entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error updating entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus getAll(Integer legalEntityCode, int start, int length,
                                String orderColumn, String orderDir) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Map<String, Object> result = maintEntityDao.getAll(
                    legalEntityCode, start, length, orderColumn, orderDir);
            serviceStatus.setStatus("success");
            serviceStatus.setResult(result.get("data"));
            serviceStatus.setTotal((Long) result.get("total"));
        } catch (Exception e) {
            logger.error("Error fetching entities", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching entities: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus get(Integer legalEntityCode, String unitCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintEntity> entity = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    legalEntityCode, unitCode);
            if (entity.isPresent()) {
                serviceStatus.setStatus("success");
                serviceStatus.setResult(entity.get());
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Entity not found");
            }
        } catch (Exception e) {
            logger.error("Error fetching entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus delete(Integer legalEntityCode, String unitCode, String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintEntity> entity = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    legalEntityCode, unitCode);
            if (entity.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Entity not found");
                return serviceStatus;
            }

            MaintEntity dbEntity = entity.get();
            dbEntity.setStatus("D");
            dbEntity.setMakerTimestamp(new Date());
            dbEntity.setMaker(makerId);
            maintEntityRepository.save(dbEntity);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Entity deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error deleting entity: " + e.getMessage());
        }
        return serviceStatus;
    }

    @Override
    public ServiceStatus authorize(MaintEntity maintEntity) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<MaintEntity> existing = maintEntityRepository.findByLegalEntityCodeAndUnitCode(
                    maintEntity.getLegalEntityCode(), maintEntity.getUnitCode());
            if (existing.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("Entity not found");
                return serviceStatus;
            }

            MaintEntity dbEntity = existing.get();
            dbEntity.setStatus("A");
            dbEntity.setChecker(maintEntity.getChecker());
            dbEntity.setCheckerTimestamp(new Date());
            maintEntityRepository.save(dbEntity);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("Entity authorized successfully");
            serviceStatus.setResult(dbEntity);
        } catch (Exception e) {
            logger.error("Error authorizing entity", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error authorizing entity: " + e.getMessage());
        }
        return serviceStatus;
    }
}
