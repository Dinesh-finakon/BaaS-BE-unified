package com.bankaudit.superwise.dao;

import java.util.List;

import com.bankaudit.superwise.model.MaintHealthIndex;

public interface MaintHealthIndexDao {

    List<MaintHealthIndex> getAll(Integer legalEntityCode);

    MaintHealthIndex getByCode(Integer legalEntityCode, String healthIndexCode);

    void save(MaintHealthIndex maintHealthIndex);

    void update(MaintHealthIndex maintHealthIndex);

    void delete(MaintHealthIndex maintHealthIndex);
}
