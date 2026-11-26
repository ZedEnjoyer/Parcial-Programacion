package src.dao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.Excepciones.VehiculoYaDentroException;
import src.modelo.Vehiculo;

public interface VehiculoDAO {
    void guardar(Vehiculo vehiculo) throws SQLException, VehiculoYaDentroException;
    void actualizar(Vehiculo vehiculo) throws SQLException, VehiculoYaDentroException;
    void eliminar(int idRegistro) throws SQLException;
    List<Vehiculo> listarTodos() throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException;
    List<Vehiculo> consultarVehiculosDentro() throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException;
    Map<String, Double> consultarRecaudoPorDia(LocalDate fecha) throws SQLException, IdentificadorInvalidoException, SalidaInvalidaException;
}