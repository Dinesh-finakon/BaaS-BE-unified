package com.bankaudit.dao;

import java.util.List;
import java.util.Map;

public interface UserDao extends Dao {

    Map<String, Object> getAllUsers(Integer legalEntityCode, int start, int length);

    List<?> getUserRoles(Integer legalEntityCode, String userId);
}
