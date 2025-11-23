package spring.ensemblelyservice.exception;

/**
 * 409 Conflict 예외
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
