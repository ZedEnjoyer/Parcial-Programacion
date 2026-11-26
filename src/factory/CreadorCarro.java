package factory;
import java.time.LocalDateTime;

import Excepciones.IdentificadorInvalidoException;
import Excepciones.SalidaInvalidaException;
import modelo.Carro;
import modelo.Vehiculo;

public class CreadorCarro extends CreadorVehiculo {
    @Override
    public Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        return new Carro(id, propietario, ingreso, salida, lavado);
    }
}