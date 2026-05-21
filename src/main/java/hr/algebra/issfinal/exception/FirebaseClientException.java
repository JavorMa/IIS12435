package hr.algebra.issfinal.exception;

public class FirebaseClientException extends RuntimeException {

    public FirebaseClientException(String message) {
        super(message);
    }

    public FirebaseClientException(String message, Throwable cause) {
        super(message, cause);
    }
}