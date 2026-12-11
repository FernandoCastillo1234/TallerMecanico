package org.example.hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryProvider {

    private final static SessionFactory sessionFactory = new Configuration()
            .configure()
            .setCredentials(System.getenv("USER"), System.getenv("PASSWORD"))
            .buildSessionFactory();

    private SessionFactoryProvider() {
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
