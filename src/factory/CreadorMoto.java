package factory;
import java.time.LocalDateTime;

import Excepciones.IdentificadorInvalidoException;
import Excepciones.SalidaInvalidaException;
import modelo.Moto;
import modelo.Vehiculo;

public class CreadorMoto extends CreadorVehiculo {
    @Override
    public Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        return new Moto(id, propietario, ingreso, salida, lavado);
    }
}