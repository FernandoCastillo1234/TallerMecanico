package org.example.jdbc;

import org.example.ficheros.CitaJson;
import org.example.ficheros.ClienteJson;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private final DataSource ds;

    public JdbcService(DataSource ds) {
        this.ds = ds;
    }

    public int importarClientes(List<ClienteJson> clientes) {
        int insertados = 0;
        try (Connection conn = ds.getConnection()) {
            for (ClienteJson cliente : clientes) {
                if (!existeCliente(conn, cliente.nombre(), cliente.personaContacto())) {
                    int idCliente = insertarCliente(conn, cliente);
                    for (CitaJson cita : cliente.citas()) {
                        insertarCita(conn, idCliente, cita.fecha(), cita.motivo(), cita.importe());
                    }
                    insertados++;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return insertados;
    }

    public void registrarCita(Integer idCliente, LocalDate fecha, String motivo, BigDecimal importe) {
        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertarCita(conn, idCliente, fecha, motivo, importe);
                String sql = "update cliente set ultima_cita = ? where id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDate(1, Date.valueOf(fecha));
                    ps.setInt(2, idCliente);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No existe el cliente " + idCliente);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<Integer, BigDecimal> facturacionPorCliente() {
        // LinkedHashMap para mantener el orden por id
        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        // LEFT JOIN para que salgan también los clientes sin citas con 0
        String sql = """
                select c.id, coalesce(sum(ci.importe), 0) as total
                from cliente c left join cita ci on ci.cliente_id = c.id
                group by c.id order by c.id""";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt("id"), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return facturacion;
    }

    private boolean existeCliente(Connection conn, String nombre, String personaContacto) throws SQLException {
        String sql = "select count(*) from cliente where nombre = ? and persona_contacto = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, personaContacto);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private int insertarCliente(Connection conn, ClienteJson cliente) throws SQLException {
        String sql = """
                insert into cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita)
                values (?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.nombre());
            ps.setString(2, cliente.tipo());
            ps.setDate(3, cliente.fechaAlta() == null ? null : Date.valueOf(cliente.fechaAlta()));
            ps.setString(4, cliente.personaContacto());
            ps.setString(5, cliente.telefonoContacto());
            ps.setDate(6, cliente.ultimaCita() == null ? null : Date.valueOf(cliente.ultimaCita()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insertarCita(Connection conn, Integer idCliente, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        String sql = "insert into cita (fecha, motivo, importe, cliente_id) values (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setString(2, motivo);
            ps.setBigDecimal(3, importe);
            ps.setInt(4, idCliente);
            ps.executeUpdate();
        }
    }
}
