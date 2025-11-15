package hu.informula.movie.info.service.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public abstract class MockWebServerTestSupport {

    private Deque<String> responses;
    protected List<URI> recordedRequests;
    protected WebClient webClient;

    @BeforeEach
    void setUpWebClient() {
        responses = new ArrayDeque<>();
        recordedRequests = new ArrayList<>();
        webClient = WebClient.builder()
                .exchangeFunction(clientRequest -> {
                    recordedRequests.add(clientRequest.url());
                    final var body = responses.poll();
                    if (body == null) {
                        return Mono.error(new IllegalStateException("No mock response configured"));
                    }
                    return Mono.just(okJson(body));
                })
                .build();
    }

    protected void enqueueJsonResponse(final String body) {
        responses.add(body);
    }

    private ClientResponse okJson(final String body) {
        return ClientResponse.create(HttpStatus.OK)
                .header("Content-Type", "application/json")
                .body(body)
                .build();
    }
}
