package org.example.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;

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

    public Optional<Cliente> buscarFichaCompleta(Integer idCliente) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            // Con join fetch se cargan el cliente y sus citas a la vez, porque las citas son LAZY y no se cargan solas, así que al cerrar la sesión ya no se podrían ver
            Optional<Cliente> cliente = session.createQuery(
                            "from Cliente c left join fetch c.citas where c.id = :id", Cliente.class)
                    .setParameter("id", idCliente)
                    .uniqueResultOptional();
            tx.commit();
            return cliente;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Error al buscar el cliente", e);
        }
    }

    public void moverCita(Integer idCita, Integer idClienteDestino) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Cita cita = session.find(Cita.class, idCita);
            Cliente destino = session.find(Cliente.class, idClienteDestino);
            if (cita == null) throw new IllegalArgumentException("No existe la cita " + idCita);
            if (destino == null) throw new IllegalArgumentException("No existe el cliente " + idClienteDestino);

            cita.getCliente().removeCita(cita);
            destino.addCita(cita);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Error al mover la cita", e);
        }
    }
}
