package com.bankaudit.audit.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import com.bankaudit.audit.model.AuditObservation;
import com.bankaudit.dao.AbstractDao;

@Repository
@Transactional
public class AuditObservationDaoImpl extends AbstractDao implements AuditObservationDao {

    @Override
    public List<AuditObservation> getObservationsByPlan(Integer legalEntityCode, String auditPlanCode) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<AuditObservation> cq = cb.createQuery(AuditObservation.class);
        Root<AuditObservation> root = cq.from(AuditObservation.class);

        cq.where(
                cb.equal(root.get("legalEntityCode"), legalEntityCode),
                cb.equal(root.get("auditPlanCode"), auditPlanCode)
        );
        cq.orderBy(cb.asc(root.get("auditObservationCode")));

        return getEntityManager().createQuery(cq).getResultList();
    }

    @Override
    public AuditObservation getObservationByCode(Integer legalEntityCode, String observationCode, String planCode) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<AuditObservation> cq = cb.createQuery(AuditObservation.class);
        Root<AuditObservation> root = cq.from(AuditObservation.class);

        cq.where(
                cb.equal(root.get("legalEntityCode"), legalEntityCode),
                cb.equal(root.get("auditObservationCode"), observationCode),
                cb.equal(root.get("auditPlanCode"), planCode)
        );

        List<AuditObservation> results = getEntityManager().createQuery(cq).getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
