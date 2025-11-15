package hu.informula.movie.info.service.repository;

import hu.informula.movie.info.service.model.ApiSource;
import hu.informula.movie.info.service.model.entity.SearchQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("SearchQueryRepository")
class SearchQueryRepositoryTest {

    private final TestEntityManager entityManager;
    private final SearchQueryRepository repository;

    @Autowired
    SearchQueryRepositoryTest(final TestEntityManager entityManager, final SearchQueryRepository repository) {
        this.entityManager = entityManager;
        this.repository = repository;
    }

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("persists search queries with generated ids")
        void givenNewEntityWhenSavingThenAssignIdAndPersistFields() {
            final var entity = SearchQuery.builder()
                    .title("inception")
                    .apiSource(ApiSource.OMDB)
                    .requestedAt(Instant.now())
                    .build();

            final var saved = repository.save(entity);

            assertAll(
                    () -> assertNotNull(saved.getId()),
                    () -> assertEquals("inception", saved.getTitle()),
                    () -> assertEquals(ApiSource.OMDB, saved.getApiSource()),
                    () -> assertNotNull(saved.getRequestedAt())
            );
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("returns every persisted query")
        void givenExistingEntitiesWhenFindingAllThenReturnAllRows() {
            entityManager.persist(SearchQuery.builder()
                    .title("matrix")
                    .apiSource(ApiSource.TMDB)
                    .requestedAt(Instant.now())
                    .build());
            entityManager.persist(SearchQuery.builder()
                    .title("inception")
                    .apiSource(ApiSource.OMDB)
                    .requestedAt(Instant.now())
                    .build());
            entityManager.flush();

            final var queries = repository.findAll();

            assertEquals(2, queries.size());
        }
    }
}
