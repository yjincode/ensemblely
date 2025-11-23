package spring.ensemblelyservice.exception;

/**
 * 403 Forbidden 예외
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
