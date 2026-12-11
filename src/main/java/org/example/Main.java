package org.example;

import org.example.ficheros.ClienteJson;
import org.example.ficheros.FicherosService;
import org.example.hibernate.Cita;
import org.example.hibernate.Cliente;
import org.example.hibernate.HibernateService;
import org.example.hibernate.SessionFactoryProvider;
import org.example.jdbc.DataSourceFactory;
import org.example.jdbc.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {

    static void main() {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource());
        HibernateService hibernateService = new HibernateService(SessionFactoryProvider.getSessionFactory());

        System.out.println("H1 leerClientes");
        List<ClienteJson> clientes = ficherosService.leerClientes("clientes.json");
        clientes.forEach(System.out::println);
        System.out.println("-".repeat(80));

        System.out.println("H2 generarAgenda");
        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 2, 18), "agenda_2026-02-18.txt");
        ficherosService.generarAgenda(clientes, LocalDate.of(2025, 3, 5), "agenda_2025-03-05.txt");
        System.out.println("Agendas generadas");
        System.out.println("-".repeat(80));

        System.out.println("H3 importarClientes");
        System.out.println("Primera importación: " + jdbcService.importarClientes(clientes) + " clientes insertados");
        System.out.println("Segunda importación: " + jdbcService.importarClientes(clientes) + " clientes insertados");
        System.out.println("-".repeat(80));

        System.out.println("H4 registrarCita");
        jdbcService.registrarCita(1, LocalDate.of(2026, 12, 11), "Cambio de luces", new BigDecimal("60.00"));
        System.out.println("Cita registrada para el cliente 1");
        try {
            jdbcService.registrarCita(999, LocalDate.of(2026, 12, 11), "Cita imposible", new BigDecimal("10.00"));
        } catch (RuntimeException e) {
            System.out.println("El cliente 999 no existe, no se guarda nada");
        }
        System.out.println("-".repeat(80));

        System.out.println("H5 facturacionPorCliente");
        jdbcService.facturacionPorCliente()
                .forEach((id, total) -> System.out.println("Cliente " + id + ": " + total + " €"));
        System.out.println("-".repeat(80));

        System.out.println("H6 guardarClienteConCitas");
        Cliente nuevo = new Cliente();
        nuevo.setNombre("Hermanos Pardo");
        nuevo.setTipo("Empresa");
        nuevo.setFechaAlta(LocalDate.of(2026, 12, 11));
        nuevo.setPersonaContacto("Luis Pardo");
        nuevo.setTelefonoContacto("611222333");
        Cita cita1 = new Cita();
        cita1.setFecha(LocalDate.of(2025, 3, 5));
        cita1.setMotivo("Cambio de aceite");
        cita1.setImporte(new BigDecimal("70.00"));
        nuevo.addCita(cita1);
        Cita cita2 = new Cita();
        cita2.setFecha(LocalDate.of(2026, 12, 11));
        cita2.setMotivo("Cambio de correa de distribución");
        cita2.setImporte(new BigDecimal("520.00"));
        nuevo.addCita(cita2);
        nuevo.setUltimaCita(cita2.getFecha());
        hibernateService.guardarClienteConCitas(nuevo);
        System.out.println("Guardado el cliente " + nuevo.getId() + " con " + nuevo.getCitas().size() + " citas");
        System.out.println("-".repeat(80));

        System.out.println("H7 buscarFichaCompleta");
        hibernateService.buscarFichaCompleta(nuevo.getId()).ifPresent(System.out::println);
        System.out.println("-".repeat(80));

        System.out.println("H8 moverCita");
        hibernateService.moverCita(cita2.getId(), 1);
        System.out.println("Cita " + cita2.getId() + " movida al cliente 1");
        hibernateService.buscarFichaCompleta(1).ifPresent(System.out::println);
        hibernateService.buscarFichaCompleta(nuevo.getId()).ifPresent(System.out::println);
        System.out.println("-".repeat(80));

        System.out.println("H9 citasCaras");
        List<Cita> caras = hibernateService.citasCaras(new BigDecimal("200"));
        // El cliente de cada cita se puede leer aquí porque en Cita la relación es EAGER y se carga junto a la cita
        for (Cita cita : caras) {
            System.out.println("%s | %-35s | %8s € | %s (%s)".formatted(cita.getFecha(), cita.getMotivo(),
                    cita.getImporte(), cita.getCliente().getNombre(), cita.getCliente().getPersonaContacto()));
        }
        System.out.println("-".repeat(80));

        SessionFactoryProvider.getSessionFactory().close();
        System.out.println("Fin de las pruebas");
    }
}
