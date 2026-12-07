package trading.exception;

public class InsufficientSharesException extends Exception {

    public InsufficientSharesException(String mensaje) {
        super(mensaje);
    }
}