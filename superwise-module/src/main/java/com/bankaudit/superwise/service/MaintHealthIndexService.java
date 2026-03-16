package com.bankaudit.superwise.service;

import java.util.List;

import com.bankaudit.superwise.model.MaintHealthIndex;

public interface MaintHealthIndexService {

    void create(MaintHealthIndex maintHealthIndex);

    void update(MaintHealthIndex maintHealthIndex);

    List<MaintHealthIndex> getAll(Integer legalEntityCode);

    MaintHealthIndex getByCode(Integer legalEntityCode, String code);

    void delete(Integer legalEntityCode, String code, String makerId);
}
