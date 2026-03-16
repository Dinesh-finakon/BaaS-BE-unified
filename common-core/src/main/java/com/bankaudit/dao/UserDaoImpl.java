package com.bankaudit.dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import com.bankaudit.model.User;

@Repository
@Transactional
public class UserDaoImpl extends AbstractDao implements UserDao {

    @Override
    public Map<String, Object> getAllUsers(Integer legalEntityCode, int start, int length) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<User> countRoot = countQuery.from(User.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(cb.equal(countRoot.get("legalEntityCode"), legalEntityCode));
        Long total = getEntityManager().createQuery(countQuery).getSingleResult();

        // Data query
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> root = cq.from(User.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("legalEntityCode"), legalEntityCode));
        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("userId")));

        List<User> data = getEntityManager().createQuery(cq)
                .setFirstResult(start)
                .setMaxResults(length)
                .getResultList();

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("total", total);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<?> getUserRoles(Integer legalEntityCode, String userId) {
        try {
            return getEntityManager()
                    .createNativeQuery("SELECT r.* FROM user_role_mapping urm " +
                            "JOIN role r ON urm.legal_entity_code = r.legal_entity_code " +
                            "AND urm.role_code = r.role_code " +
                            "WHERE urm.legal_entity_code = :legalEntityCode " +
                            "AND urm.user_id = :userId AND urm.status = 'A'")
                    .setParameter("legalEntityCode", legalEntityCode)
                    .setParameter("userId", userId)
                    .getResultList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
