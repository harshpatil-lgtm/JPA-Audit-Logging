package com.enterprise.audit.listener;

import com.enterprise.audit.context.AuditContext;
import com.enterprise.audit.entity.AuditLog;
import jakarta.persistence.*;
import java.lang.reflect.Field;
import java.time.Instant;

/**
 * JPA lifecycle listener. The demo uses a separate EntityManager/transaction
 * for audit rows so the listener does not persist AuditLog through the
 * business EntityManager currently firing the callback.
 */
public class AuditListener {
    private static volatile EntityManagerFactory entityManagerFactory;

    public static void setEntityManagerFactory(EntityManagerFactory factory) {
        entityManagerFactory = factory;
    }

    @PrePersist
    public void beforeInsert(Object entity) {
        record(entity, "CREATE");
    }

    @PreUpdate
    public void beforeUpdate(Object entity) {
        record(entity, "UPDATE");
    }

    @PreRemove
    public void beforeDelete(Object entity) {
        record(entity, "DELETE");
    }

    private void record(Object entity, String action) {
        if (entity instanceof AuditLog) {
            return; // Prevent recursive audit records.
        }

        EntityManagerFactory factory = entityManagerFactory;
        if (factory == null || !factory.isOpen()) {
            throw new IllegalStateException("AuditListener EntityManagerFactory was not initialized.");
        }

        String entityName = entity.getClass().getSimpleName();
        String entityId = extractId(entity);
        AuditLog auditLog = new AuditLog(
                entityName, entityId, action, AuditContext.getCurrentUser(), Instant.now());

        EntityManager auditEm = factory.createEntityManager();
        EntityTransaction transaction = auditEm.getTransaction();
        try {
            transaction.begin();
            auditEm.persist(auditLog);
            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        } finally {
            auditEm.close();
        }
    }

    private String extractId(Object entity) {
        Class<?> type = entity.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isAnnotationPresent(Id.class)) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(entity);
                        return value == null ? "UNASSIGNED" : value.toString();
                    } catch (ReflectiveOperationException | RuntimeException exception) {
                        throw new IllegalStateException("Could not read entity ID.", exception);
                    }
                }
            }
            type = type.getSuperclass();
        }
        return "NO_ID_FIELD";
    }
}
