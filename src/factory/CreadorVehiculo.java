package src.factory;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.modelo.Vehiculo;

public abstract class CreadorVehiculo {

    public abstract Vehiculo crearVehiculo(String id, String propietario, LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException;

    public static CreadorVehiculo obtenerFabrica(String tipo) {
        switch (tipo.trim().toLowerCase()) {
            case "carro":
                return new CreadorCarro();
            case "moto":
                return new CreadorMoto();
            case "bicicleta":
                return new CreadorBicicleta();
            default:
                throw new IllegalArgumentException("Tipo de vehículo no soportado: " + tipo);
        }
    }
}