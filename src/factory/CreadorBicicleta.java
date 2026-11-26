package src.factory;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.modelo.Bicicleta;
import src.modelo.Vehiculo;

public class CreadorBicicleta extends CreadorVehiculo {
    @Override
    public Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        return new Bicicleta(id, propietario, ingreso, salida, false);
    }
}