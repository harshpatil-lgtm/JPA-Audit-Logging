package com.enterprise.audit;

import com.enterprise.audit.context.AuditContext;
import com.enterprise.audit.entity.AuditLog;
import com.enterprise.audit.entity.Product;
import com.enterprise.audit.listener.AuditListener;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;

public class AuditDemoMain {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("auditPU");
        AuditListener.setEntityManagerFactory(emf);

        try {
            Long productId = withUser("student.user", () -> {
                EntityManager em = emf.createEntityManager();
                try {
                    em.getTransaction().begin();
                    Product product = new Product("Mechanical Keyboard", new BigDecimal("4999.00"));
                    em.persist(product);
                    em.getTransaction().commit();
                    System.out.println("Created: " + product);
                    return product.getId();
                } finally {
                    em.close();
                }
            });

            withUser("admin.reviewer", () -> {
                EntityManager em = emf.createEntityManager();
                try {
                    em.getTransaction().begin();
                    Product product = em.find(Product.class, productId);
                    product.setPrice(new BigDecimal("4599.00"));
                    em.getTransaction().commit();
                    System.out.println("Updated product price.");
                } finally {
                    em.close();
                }
                return null;
            });

            withUser("student.user", () -> {
                EntityManager em = emf.createEntityManager();
                try {
                    em.getTransaction().begin();
                    Product product = em.find(Product.class, productId);
                    em.remove(product);
                    em.getTransaction().commit();
                    System.out.println("Deleted product.");
                } finally {
                    em.close();
                }
                return null;
            });

            EntityManager readEm = emf.createEntityManager();
            try {
                List<AuditLog> logs = readEm.createQuery(
                        "SELECT a FROM AuditLog a ORDER BY a.id", AuditLog.class
                ).getResultList();

                System.out.println("\n========== AUDIT LOG RECORDS ==========");
                logs.forEach(System.out::println);
                System.out.println("Total audit records: " + logs.size());
            } finally {
                readEm.close();
            }
        } finally {
            emf.close();
        }
    }

    private static <T> T withUser(String username, java.util.concurrent.Callable<T> operation) {
        AuditContext.setCurrentUser(username);
        try {
            return operation.call();
        } catch (Exception exception) {
            throw new RuntimeException("Operation failed for user " + username, exception);
        } finally {
            AuditContext.clear();
        }
    }
}
