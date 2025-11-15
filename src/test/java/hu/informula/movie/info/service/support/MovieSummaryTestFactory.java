package hu.informula.movie.info.service.support;

import hu.informula.movie.info.service.model.dto.MovieSummary;

import java.util.List;

public final class MovieSummaryTestFactory {

    private MovieSummaryTestFactory() {
    }

    public static MovieSummary sample(final String title) {
        return MovieSummary.builder()
                .title(title)
                .year("2000")
                .directors(List.of("Sample Director"))
                .build();
    }
}
