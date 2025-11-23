package spring.ensemblelyservice.exception;

/**
 * 401 Unauthorized 예외
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
