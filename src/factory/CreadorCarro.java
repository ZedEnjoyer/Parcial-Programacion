package src.factory;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.modelo.Carro;
import src.modelo.Vehiculo;

public class CreadorCarro extends CreadorVehiculo {
    @Override
    public Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        return new Carro(id, propietario, ingreso, salida, lavado);
    }
}