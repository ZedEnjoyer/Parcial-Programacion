package src.modelo;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;

public class Carro extends Vehiculo implements Lavable {

    public Carro(String identificador, String propietario, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, boolean conLavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida, conLavado);
    }

    @Override
    protected void validarIdentificador(String id) throws IdentificadorInvalidoException {
        if (!id.matches("^[A-Z]{3}[0-9]{3}$")) {
            throw new IdentificadorInvalidoException("Identificador de Carro inválido (formato esperado ABC123): " + id);
        }
    }

    @Override
    public String getTipo() {
        return "Carro";
    }

    @Override
    public double calcularCostoParqueo() {
        return calcularPorBloques24h(3000.0, 25000.0);
    }

    @Override
    public double calcularCostoLavado() {
        return 15000.0;
    }

    @Override
    public double calcularTotalAPagar() {
        if (getFechaSalida() == null) return 0.0;
        return calcularCostoParqueo() + (isConLavado() ? calcularCostoLavado() : 0.0);
    }
}