package com.bankaudit.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import com.bankaudit.model.MaintEntity;

@Repository
@Transactional
public class MaintEntityDaoImpl extends AbstractDao implements MaintEntityDao {

    @Override
    public Map<String, Object> getAll(Integer legalEntityCode, int start, int length,
                                      String orderColumn, String orderDir) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<MaintEntity> countRoot = countQuery.from(MaintEntity.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(cb.equal(countRoot.get("legalEntityCode"), legalEntityCode));
        Long total = getEntityManager().createQuery(countQuery).getSingleResult();

        // Data query
        CriteriaQuery<MaintEntity> cq = cb.createQuery(MaintEntity.class);
        Root<MaintEntity> root = cq.from(MaintEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("legalEntityCode"), legalEntityCode));
        cq.where(predicates.toArray(new Predicate[0]));

        if (orderColumn != null && !orderColumn.isEmpty()) {
            if ("desc".equalsIgnoreCase(orderDir)) {
                cq.orderBy(cb.desc(root.get(orderColumn)));
            } else {
                cq.orderBy(cb.asc(root.get(orderColumn)));
            }
        } else {
            cq.orderBy(cb.asc(root.get("unitName")));
        }

        List<MaintEntity> data = getEntityManager().createQuery(cq)
                .setFirstResult(start)
                .setMaxResults(length)
                .getResultList();

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("total", total);
        return result;
    }
}
