package src.modelo;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;

public class Moto extends Vehiculo implements Lavable {

    public Moto(String identificador, String propietario, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, boolean conLavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida, conLavado);
    }

    @Override
    protected void validarIdentificador(String id) throws IdentificadorInvalidoException {
        if (!id.matches("^[A-Z]{3}[0-9]{2}[A-Z]$")) {
            throw new IdentificadorInvalidoException("Identificador de Moto inválido (formato esperado XYZ12D): " + id);
        }
    }

    @Override
    public String getTipo() {
        return "Moto";
    }

    @Override
    public double calcularCostoParqueo() {
        return calcularPorBloques24h(1500.0, 12000.0);
    }

    @Override
    public double calcularCostoLavado() {
        return 8000.0;
    }

    @Override
    public double calcularTotalAPagar() {
        if (getFechaSalida() == null) return 0.0;
        return calcularCostoParqueo() + (isConLavado() ? calcularCostoLavado() : 0.0);
    }
}