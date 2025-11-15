package hu.informula.movie.info.service.exception;

import lombok.Builder;

@Builder
public record ApiError(
        String timestamp,
        Integer status,
        String error,
        String message
) {
}
