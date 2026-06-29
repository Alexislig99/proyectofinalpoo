package proyectofinal.exceptions;

public class AcademicoException extends Exception {
    public AcademicoException(String message) {
        super(message);
    }

    public AcademicoException(String message, Throwable cause) {
        super(message, cause);
    }
}
