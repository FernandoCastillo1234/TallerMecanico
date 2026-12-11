package org.example;

import org.example.ficheros.ClienteJson;
import org.example.ficheros.FicherosService;
import org.example.jdbc.DataSourceFactory;
import org.example.jdbc.JdbcService;

import java.time.LocalDate;
import java.util.List;

public class Main {

    static void main() {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource());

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
    }
}
