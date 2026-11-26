package src.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.Excepciones.VehiculoYaDentroException;
import src.factory.CreadorVehiculo;
import src.modelo.Vehiculo;

public class VehiculoDAOImpl implements VehiculoDAO {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public VehiculoDAOImpl() throws SQLException {
        ConexionBD.inicializarTabla();
    }

    private boolean existeActivo(Connection conn, String identificador, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registros_parqueadero WHERE identificador = ? AND fecha_salida IS NULL AND id <> ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, identificador);
            pstmt.setInt(2, idExcluir);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void guardar(Vehiculo vehiculo) throws SQLException, VehiculoYaDentroException {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            if (vehiculo.getFechaSalida() == null && existeActivo(conn, vehiculo.getIdentificador(), -1)) {
                throw new VehiculoYaDentroException("El vehículo " + vehiculo.getIdentificador() + " ya se encuentra dentro sin registrar salida.");
            }

            String sql = "INSERT INTO registros_parqueadero (tipo, identificador, propietario, fecha_ingreso, fecha_salida, con_lavado) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, vehiculo.getTipo());
                pstmt.setString(2, vehiculo.getIdentificador());
                pstmt.setString(3, vehiculo.getPropietario());
                pstmt.setString(4, vehiculo.getFechaIngreso().format(FORMATO));
                pstmt.setString(5, vehiculo.getFechaSalida() != null ? vehiculo.getFechaSalida().format(FORMATO) : null);
                pstmt.setInt(6, vehiculo.isConLavado() ? 1 : 0);
                pstmt.executeUpdate();
            }
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws SQLException, VehiculoYaDentroException {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            if (vehiculo.getFechaSalida() == null && existeActivo(conn, vehiculo.getIdentificador(), vehiculo.getIdRegistro())) {
                throw new VehiculoYaDentroException("Ya existe otro ingreso activo para el vehículo " + vehiculo.getIdentificador() + ".");
            }

            String sql = "UPDATE registros_parqueadero SET tipo = ?, identificador = ?, propietario = ?, fecha_ingreso = ?, fecha_salida = ?, con_lavado = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, vehiculo.getTipo());
                pstmt.setString(2, vehiculo.getIdentificador());
                pstmt.setString(3, vehiculo.getPropietario());
                pstmt.setString(4, vehiculo.getFechaIngreso().format(FORMATO));
                pstmt.setString(5, vehiculo.getFechaSalida() != null ? vehiculo.getFechaSalida().format(FORMATO) : null);
                pstmt.setInt(6, vehiculo.isConLavado() ? 1 : 0);
                pstmt.setInt(7, vehiculo.getIdRegistro());
                pstmt.executeUpdate();
            }
        }
    }

    @Override
    public void eliminar(int idRegistro) throws SQLException {
        String sql = "DELETE FROM registros_parqueadero WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idRegistro);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Vehiculo> listarTodos() throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, tipo, identificador, propietario, fecha_ingreso, fecha_salida, con_lavado FROM registros_parqueadero ORDER BY id ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruirVehiculo(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Vehiculo> consultarVehiculosDentro() throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, tipo, identificador, propietario, fecha_ingreso, fecha_salida, con_lavado FROM registros_parqueadero WHERE fecha_salida IS NULL ORDER BY fecha_ingreso ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruirVehiculo(rs));
            }
        }
        return lista;
    }

    @Override
    public Map<String, Double> consultarRecaudoPorDia(LocalDate fecha) throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException {
        Map<String, Double> totales = new LinkedHashMap<>();
        totales.put("Carro", 0.0);
        totales.put("Moto", 0.0);
        totales.put("Bicicleta", 0.0);

        String sql = "SELECT id, tipo, identificador, propietario, fecha_ingreso, fecha_salida, con_lavado FROM registros_parqueadero WHERE fecha_salida LIKE ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fecha.toString() + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Vehiculo v = reconstruirVehiculo(rs);
                    totales.put(v.getTipo(), totales.get(v.getTipo()) + v.calcularTotalAPagar());
                }
            }
        }
        return totales;
    }

    private Vehiculo reconstruirVehiculo(ResultSet rs) throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException {
        String tipo = rs.getString("tipo");
        String id = rs.getString("identificador");
        String propietario = rs.getString("propietario");
        LocalDateTime ingreso = LocalDateTime.parse(rs.getString("fecha_ingreso"), FORMATO);
        String salidaStr = rs.getString("fecha_salida");
        LocalDateTime salida = (salidaStr != null && !salidaStr.isEmpty()) ? LocalDateTime.parse(salidaStr, FORMATO) : null;
        boolean lavado = rs.getInt("con_lavado") == 1;

        CreadorVehiculo fabrica = CreadorVehiculo.obtenerFabrica(tipo);
        Vehiculo v = fabrica.crearVehiculo(id, propietario, ingreso, salida, lavado);
        v.setIdRegistro(rs.getInt("id"));
        return v;
    }
}