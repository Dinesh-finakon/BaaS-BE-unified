package com.bankaudit.dao;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.bankaudit.model.MaintAuditGroup;
import com.bankaudit.model.MaintAuditSubgroup;
import com.bankaudit.model.MaintEntity;

public abstract class AbstractDao implements Dao {

    @PersistenceContext
    private EntityManager entityManager;

    protected EntityManager getEntityManager() {
        return entityManager;
    }

    @Override
    public void save(Object entity) {
        entityManager.persist(entity);
    }

    @Override
    public void saveOrUpdate(Object entity) {
        entityManager.merge(entity);
    }

    @Override
    public void update(Object entity) {
        entityManager.merge(entity);
    }

    @Override
    public void delete(Object entity) {
        entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
    }

    @Override
    public void deleteById(Class<?> classInstance, Serializable id) {
        Object entity = entityManager.find(classInstance, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    public <T> T get(Class<T> classInstance, Serializable id) {
        return entityManager.find(classInstance, id);
    }

    @Override
    public <T> List<T> getAll(Class<T> classInstance) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(classInstance);
        Root<T> root = cq.from(classInstance);
        cq.select(root);
        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public <T> T getUniqueEntityByMatchingProperties(Class<T> classInstance, Map<String, Object> properties) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(classInstance);
        Root<T> root = cq.from(classInstance);

        List<Predicate> predicates = new ArrayList<>();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            predicates.add(cb.equal(root.get(entry.getKey()), entry.getValue()));
        }
        cq.where(predicates.toArray(new Predicate[0]));

        try {
            return entityManager.createQuery(cq).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public <T> List<T> getEntitiesByMatchingProperties(Class<T> classInstance, Map<String, Object> properties) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(classInstance);
        Root<T> root = cq.from(classInstance);

        List<Predicate> predicates = new ArrayList<>();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            predicates.add(cb.equal(root.get(entry.getKey()), entry.getValue()));
        }
        cq.where(predicates.toArray(new Predicate[0]));

        // Apply ordering for specific entity types
        applyOrdering(classInstance, cb, cq, root);

        return entityManager.createQuery(cq).getResultList();
    }

    private <T> void applyOrdering(Class<T> classInstance, CriteriaBuilder cb,
                                    CriteriaQuery<T> cq, Root<T> root) {
        String orderField = getOrderField(classInstance);
        if (orderField != null) {
            cq.orderBy(cb.asc(root.get(orderField)));
        }
    }

    private <T> String getOrderField(Class<T> classInstance) {
        String className = classInstance.getSimpleName();
        switch (className) {
            case "EntityLevelCodeDesc":
                return "levelCode";
            case "MaintAuditActivity":
                return "activityName";
            case "MaintAuditGroup":
                return "auditGroupName";
            case "MaintAuditProcess":
                return "processName";
            case "MaintAuditSubgroup":
                return "auditSubGroupName";
            case "MaintCriticality":
                return "criticalityDesc";
            case "MaintEntity":
                return "unitName";
            default:
                return null;
        }
    }

    @Override
    public void flushSession() {
        entityManager.flush();
        entityManager.clear();
    }
}
