package src.Excepciones;
public class SalidaInvalidaException extends Exception {
    public SalidaInvalidaException(String mensaje) {
        super(mensaje);
    }
}