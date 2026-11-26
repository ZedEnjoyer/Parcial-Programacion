package src.modelo;
import java.time.Duration;
import java.time.LocalDateTime;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;

public abstract class Vehiculo {
    private int idRegistro;
    private String identificador;
    private String propietario;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private boolean conLavado;

    public Vehiculo(String identificador, String propietario, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, boolean conLavado)
            throws IdentificadorInvalidoException, SalidaInvalidaException {
        setIdentificador(identificador);
        setPropietario(propietario);
        setFechaIngreso(fechaIngreso);
        setFechaSalida(fechaSalida);
        setConLavado(conLavado);
    }

    protected abstract void validarIdentificador(String id) throws IdentificadorInvalidoException;
    public abstract String getTipo();
    public abstract double calcularCostoParqueo();
    public abstract double calcularTotalAPagar();

    protected long calcularHorasCobrables() {
        if (fechaSalida == null) return 0;
        long minutos = Duration.between(fechaIngreso, fechaSalida).toMinutes();
        if (minutos <= 0) return 0;
        return (long) Math.ceil(minutos / 60.0);
    }

    protected double calcularPorBloques24h(double tarifaHora, double maximo24h) {
        if (fechaSalida == null) return 0.0;
        long horasTotales = calcularHorasCobrables();
        long diasCompletos = horasTotales / 24;
        long horasRestantes = horasTotales % 24;

        double costoDias = diasCompletos * maximo24h;
        double costoRestante = Math.min(horasRestantes * tarifaHora, maximo24h);
        return costoDias + costoRestante;
    }

    // Getters y Setters con validación
    public int getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(int idRegistro) {
        this.idRegistro = idRegistro;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) throws IdentificadorInvalidoException {
        if (identificador == null || identificador.trim().isEmpty()) {
            throw new IdentificadorInvalidoException("El identificador no puede estar vacío.");
        }
        String idMayus = identificador.trim().toUpperCase();
        validarIdentificador(idMayus);
        this.identificador = idMayus;
    }

    public String getPropietario() {
        return propietario;
    }

    public void setPropietario(String propietario) throws IdentificadorInvalidoException {
        if (propietario == null || propietario.trim().isEmpty()) {
            throw new IdentificadorInvalidoException("El nombre del propietario es obligatorio.");
        }
        this.propietario = propietario.trim();
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) throws SalidaInvalidaException {
        if (fechaIngreso == null) {
            throw new SalidaInvalidaException("La fecha de ingreso es obligatoria.");
        }
        if (this.fechaSalida != null && !this.fechaSalida.isAfter(fechaIngreso)) {
            throw new SalidaInvalidaException("La salida debe ser posterior a la fecha de ingreso.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) throws SalidaInvalidaException {
        if (fechaSalida != null && this.fechaIngreso != null && !fechaSalida.isAfter(this.fechaIngreso)) {
            throw new SalidaInvalidaException("La fecha/hora de salida debe ser estrictamente posterior al ingreso.");
        }
        this.fechaSalida = fechaSalida;
    }

    public boolean isConLavado() {
        return conLavado;
    }

    public void setConLavado(boolean conLavado) {
        this.conLavado = conLavado;
    }
}