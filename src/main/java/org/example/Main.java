package org.example;

import org.example.ficheros.ClienteJson;
import org.example.ficheros.FicherosService;

import java.util.List;

public class Main {

    static void main() {
        FicherosService ficherosService = new FicherosService();

        System.out.println("H1 leerClientes");
        List<ClienteJson> clientes = ficherosService.leerClientes("clientes.json");
        clientes.forEach(System.out::println);
        System.out.println("-".repeat(80));
    }
}
