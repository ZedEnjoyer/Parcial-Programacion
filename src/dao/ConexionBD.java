package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/parklibre_db?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public static void inicializarTabla() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS registros_parqueadero (" +
                     "id INT PRIMARY KEY AUTO_INCREMENT, " +
                     "tipo VARCHAR(20) NOT NULL, " +
                     "identificador VARCHAR(15) NOT NULL, " +
                     "propietario VARCHAR(100) NOT NULL, " +
                     "fecha_ingreso VARCHAR(20) NOT NULL, " +
                     "fecha_salida VARCHAR(20), " +
                     "con_lavado TINYINT(1) NOT NULL DEFAULT 0)";
        try (Connection conn = obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }
}