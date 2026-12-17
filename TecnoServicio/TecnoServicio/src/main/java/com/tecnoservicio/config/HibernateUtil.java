package com.tecnoservicio.config;
import com.tecnoservicio.model.*;
import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import java.util.function.Function;

public final class HibernateUtil {
    private static SessionFactory factory;
    private HibernateUtil() {}
    public static synchronized SessionFactory factory() {
        if (factory == null) {
            String password = System.getenv("DB_PASSWORD");
            if (password == null) throw new IllegalStateException("Configura DB_PASSWORD antes de iniciar.");
            factory = new Configuration().configure()
                .setProperty("hibernate.connection.url", System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/bd_mantenimiento"))
                .setProperty("hibernate.connection.username", System.getenv().getOrDefault("DB_USER", "postgres"))
                .setProperty("hibernate.connection.password", password)
                .addAnnotatedClass(Equipo.class).addAnnotatedClass(Tecnico.class).addAnnotatedClass(Orden.class)
                .buildSessionFactory();
        }
        return factory;
    }
    public static <T> T tx(Function<Session,T> action) {
        try (Session session = factory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                T result = action.apply(session);
                transaction.commit();
                return result;
            } catch (RuntimeException ex) {
                if (transaction.isActive()) try { transaction.rollback(); } catch (RuntimeException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }
    public static synchronized void close() { if (factory != null) { factory.close(); factory = null; } }
}
