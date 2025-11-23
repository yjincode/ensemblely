package spring.ensemblelyservice.exception;

/**
 * 503 Service Unavailable 예외
 */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
