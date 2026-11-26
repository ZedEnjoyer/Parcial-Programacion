package src.dao;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:sqlite:parklibre.db";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarTabla() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS registros_parqueadero (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "tipo VARCHAR(20) NOT NULL, " +
                     "identificador VARCHAR(15) NOT NULL, " +
                     "propietario VARCHAR(100) NOT NULL, " +
                     "fecha_ingreso VARCHAR(20) NOT NULL, " +
                     "fecha_salida VARCHAR(20), " +
                     "con_lavado INTEGER NOT NULL DEFAULT 0)";
        try (Connection conn = obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }
}