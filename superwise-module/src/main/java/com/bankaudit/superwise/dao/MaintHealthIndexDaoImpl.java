package com.bankaudit.superwise.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bankaudit.dao.AbstractDao;
import com.bankaudit.superwise.model.MaintHealthIndex;

@Repository
@Transactional
public class MaintHealthIndexDaoImpl extends AbstractDao implements MaintHealthIndexDao {

    @Override
    public List<MaintHealthIndex> getAll(Integer legalEntityCode) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("legalEntityCode", legalEntityCode);
        return getEntitiesByMatchingProperties(MaintHealthIndex.class, properties);
    }

    @Override
    public MaintHealthIndex getByCode(Integer legalEntityCode, String healthIndexCode) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("legalEntityCode", legalEntityCode);
        properties.put("healthIndexCode", healthIndexCode);
        return getUniqueEntityByMatchingProperties(MaintHealthIndex.class, properties);
    }

    @Override
    public void save(MaintHealthIndex maintHealthIndex) {
        super.save(maintHealthIndex);
    }

    @Override
    public void update(MaintHealthIndex maintHealthIndex) {
        super.update(maintHealthIndex);
    }

    @Override
    public void delete(MaintHealthIndex maintHealthIndex) {
        super.delete(maintHealthIndex);
    }
}
