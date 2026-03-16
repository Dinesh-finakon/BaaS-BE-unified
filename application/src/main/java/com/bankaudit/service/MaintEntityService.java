package com.bankaudit.service;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.model.MaintEntity;

public interface MaintEntityService {

    ServiceStatus create(MaintEntity maintEntity);

    ServiceStatus update(MaintEntity maintEntity);

    ServiceStatus getAll(Integer legalEntityCode, int start, int length, String orderColumn, String orderDir);

    ServiceStatus get(Integer legalEntityCode, String unitCode);

    ServiceStatus delete(Integer legalEntityCode, String unitCode, String makerId);

    ServiceStatus authorize(MaintEntity maintEntity);
}
