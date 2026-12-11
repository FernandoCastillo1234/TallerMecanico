package org.example.ficheros;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FicherosService {

    public List<ClienteJson> leerClientes(String ruta) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(ruta), new TypeReference<List<ClienteJson>>() {});
    }

    public void generarAgenda(List<ClienteJson> clientes, LocalDate fecha, String ruta) {
        List<String> lineas = new ArrayList<>();
        for (ClienteJson cliente : clientes) {
            for (CitaJson cita : cliente.citas()) {
                if (cita.fecha().equals(fecha)) {
                    lineas.add(cliente.nombre() + " - " + cita.motivo());
                }
            }
        }
        Collections.sort(lineas);

        try (BufferedWriter bfw = new BufferedWriter(new FileWriter(ruta))) {
            bfw.write("AGENDA DEL " + fecha);
            bfw.newLine();
            bfw.write("=".repeat(20));
            bfw.newLine();
            if (lineas.isEmpty()) {
                bfw.write("No hay citas para este día");
                bfw.newLine();
            }
            for (String linea : lineas) {
                bfw.write(linea);
                bfw.newLine();
            }
            bfw.newLine();
            bfw.write("Total de citas: " + lineas.size());
            bfw.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
