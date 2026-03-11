package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.List;

public class ClientDemo {

    public static void main(String[] args) {
        // 1) Insert some sample Service records
        insertSampleServices();

        // 2) Update an existing service by ID using HQL named parameters
        updateServiceNameAndStatus(1L, "Updated Service Name", "COMPLETED");

        // 3) Query and print all services
        printAllServices();

        HibernateUtil.shutdown();
    }

    private static void insertSampleServices() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction txn = session.beginTransaction();

            Service s1 = new Service("Network Setup", LocalDate.now().minusDays(3), "PENDING", "Initial network installation");
            Service s2 = new Service("Security Audit", LocalDate.now().minusDays(1), "IN_PROGRESS", "Performing security assessments");
            Service s3 = new Service("Server Migration", LocalDate.now(), "PENDING", "Migrating server to new host");

            session.persist(s1);
            session.persist(s2);
            session.persist(s3);

            txn.commit();

            System.out.println("Inserted sample services (IDs: " + s1.getId() + ", " + s2.getId() + ", " + s3.getId() + ")");
        }
    }

    private static void updateServiceNameAndStatus(Long serviceId, String newName, String newStatus) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction txn = session.beginTransaction();

            String hql = "update Service set name = :name, status = :status where id = :id";
            Query<?> query = session.createQuery(hql);
            query.setParameter("name", newName);
            query.setParameter("status", newStatus);
            query.setParameter("id", serviceId);

            int affectedRows = query.executeUpdate();
            txn.commit();

            System.out.println("Updated " + affectedRows + " row(s) for service id=" + serviceId);
        }
    }

    private static void printAllServices() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Service> services = session.createQuery("from Service", Service.class).list();
            System.out.println("\nAll Services:");
            services.forEach(System.out::println);
        }
    }
}
