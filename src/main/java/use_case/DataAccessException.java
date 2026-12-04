package use_case;

/**
 * Thrown by data access objects when data cannot be loaded or stored,
 * for example because the network or a file is unavailable.
 */
public class DataAccessException extends Exception {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
