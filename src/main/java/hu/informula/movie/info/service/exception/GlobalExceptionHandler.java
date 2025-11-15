package hu.informula.movie.info.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MovieNotFoundException.class)
    public ApiError handleMovieNotFoundException(final MovieNotFoundException ex) {
        return ApiError.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Movie not found")
                .message(ex.getLocalizedMessage())
                .build();
    }

    @ExceptionHandler(ExternalApiException.class)
    public ApiError handleExternalApiException(final ExternalApiException ex) {
        return ApiError.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.BAD_GATEWAY.value())
                .error("External API error")
                .message(ex.getLocalizedMessage())
                .build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiError handleIllegalArgumentException(final IllegalArgumentException ex) {
        return ApiError.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Invalid request parameter")
                .message(ex.getLocalizedMessage())
                .build();
    }

    @ExceptionHandler(Exception.class)
    public ApiError handleGenericException(final Exception ex) {
        return ApiError.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal server error")
                .message(ex.getLocalizedMessage())
                .build();
    }
}
