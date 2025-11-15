package hu.informula.movie.info.service.exception;

public class ExternalApiException extends RuntimeException {
    public ExternalApiException(final String message) {
        super(message);
    }

    public ExternalApiException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
