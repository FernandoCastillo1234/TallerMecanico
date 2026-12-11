package org.example.ficheros;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CitaJson(Integer id, LocalDate fecha, String motivo, BigDecimal importe) {
}
