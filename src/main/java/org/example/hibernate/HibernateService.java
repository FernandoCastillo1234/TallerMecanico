package org.example.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class HibernateService {

    private final SessionFactory sf;

    public HibernateService(SessionFactory sf) {
        this.sf = sf;
    }

    public Cliente guardarClienteConCitas(Cliente cliente) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            session.persist(cliente);
            // Sin cascade, se guarda cada cita en la misma transacción
            for (Cita cita : cliente.getCitas()) {
                session.persist(cita);
            }
            tx.commit();
            return cliente;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Error al guardar el cliente", e);
        }
    }
}
