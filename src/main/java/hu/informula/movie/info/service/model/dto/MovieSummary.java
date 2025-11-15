package hu.informula.movie.info.service.model.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record MovieSummary(
        String title,
        String year,
        List<String> directors
) {
}
