package hu.informula.movie.info.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MovieInfoServiceApplication {

    static void main(final String[] args) {
        SpringApplication.run(MovieInfoServiceApplication.class, args);
    }

}
