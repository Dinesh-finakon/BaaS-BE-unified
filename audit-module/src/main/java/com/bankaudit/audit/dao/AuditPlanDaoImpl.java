package com.bankaudit.audit.dao;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import com.bankaudit.audit.model.AuditPlan;
import com.bankaudit.dao.AbstractDao;

@Repository
@Transactional
public class AuditPlanDaoImpl extends AbstractDao implements AuditPlanDao {

    @Override
    public List<AuditPlan> getAuditPlans(Integer legalEntityCode, String status) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<AuditPlan> cq = cb.createQuery(AuditPlan.class);
        Root<AuditPlan> root = cq.from(AuditPlan.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("legalEntityCode"), legalEntityCode));
        if (status != null && !status.isEmpty()) {
            predicates.add(cb.equal(root.get("status"), status));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get("auditPlanCode")));

        return getEntityManager().createQuery(cq).getResultList();
    }

    @Override
    public AuditPlan getAuditPlanByCode(Integer legalEntityCode, String auditPlanCode) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<AuditPlan> cq = cb.createQuery(AuditPlan.class);
        Root<AuditPlan> root = cq.from(AuditPlan.class);

        cq.where(
                cb.equal(root.get("legalEntityCode"), legalEntityCode),
                cb.equal(root.get("auditPlanCode"), auditPlanCode)
        );

        List<AuditPlan> results = getEntityManager().createQuery(cq).getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
