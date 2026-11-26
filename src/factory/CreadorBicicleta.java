package factory;
import java.time.LocalDateTime;

import Excepciones.IdentificadorInvalidoException;
import Excepciones.SalidaInvalidaException;
import modelo.Bicicleta;
import modelo.Vehiculo;

public class CreadorBicicleta extends CreadorVehiculo {
    @Override
    public Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        return new Bicicleta(id, propietario, ingreso, salida, false);
    }
}