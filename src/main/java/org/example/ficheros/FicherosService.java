package org.example.ficheros;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

public class FicherosService {

    public List<ClienteJson> leerClientes(String ruta) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(ruta), new TypeReference<List<ClienteJson>>() {});
    }
}
