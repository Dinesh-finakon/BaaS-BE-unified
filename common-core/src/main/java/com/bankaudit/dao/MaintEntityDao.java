package com.bankaudit.dao;

import java.util.Map;

public interface MaintEntityDao extends Dao {

    Map<String, Object> getAll(Integer legalEntityCode, int start, int length,
                               String orderColumn, String orderDir);
}
