package src.modelo;
import java.time.Duration;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;

public class Bicicleta extends Vehiculo {

    public Bicicleta(String identificador, String propietario, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, boolean conLavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida, false);
    }

    @Override
    protected void validarIdentificador(String id) throws IdentificadorInvalidoException {
        if (!id.matches("^BIC-[0-9]{4}$")) {
            throw new IdentificadorInvalidoException("Identificador de Bicicleta inválido (formato esperado BIC-0042): " + id);
        }
    }

    @Override
    public void setConLavado(boolean conLavado) {
        // Las bicicletas nunca tienen lavado
        super.setConLavado(false);
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public double calcularCostoParqueo() {
        if (getFechaSalida() == null) return 0.0;
        long minutos = Duration.between(getFechaIngreso(), getFechaSalida()).toMinutes();
        if (minutos <= 30) {
            return 0.0;
        }
        long horasDesdeIngreso = (long) Math.ceil(minutos / 60.0);
        return horasDesdeIngreso * 500.0;
    }

    @Override
    public double calcularTotalAPagar() {
        return calcularCostoParqueo();
    }
}