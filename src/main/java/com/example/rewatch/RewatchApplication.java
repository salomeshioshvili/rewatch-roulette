package com.example.rewatch;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class RewatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(RewatchApplication.class, args);
	}

	// Runs first: fill the database with starter movies, but only if it is empty
	@Bean
	@Order(1)
	CommandLineRunner seed(MovieRepository movies) {
		return args -> {
			if (movies.count() > 0) {
				return;
			}
			movies.saveAll(List.of(
					new LoggedMovie(null, "Coco", 9, "sad", LocalDate.now().minusYears(2)),
					new LoggedMovie(null, "The Princess Bride", 10, "cozy", LocalDate.now().minusYears(3)),
					new LoggedMovie(null, "Mad Max: Fury Road", 8, "hyped", LocalDate.now().minusMonths(18)),
					new LoggedMovie(null, "Spirited Away", 9, "nostalgic", LocalDate.now().minusYears(4)),
					new LoggedMovie(null, "Toy Story", 8, "nostalgic", LocalDate.now().minusYears(2)),
					new LoggedMovie(null, "Cats", 3, "cozy", LocalDate.now().minusYears(5)),
					new LoggedMovie(null, "Inception", 9, "hyped", LocalDate.now().minusMonths(2)),
					new LoggedMovie(null, "Paddington 2", 10, "cozy", LocalDate.now().minusDays(20))));
		};
	}

	// Runs second: call our own API over HTTP, now logging in with Basic auth
	@Bean
	@Order(2)
	CommandLineRunner demo() {
		return args -> {
			RestClient client = RestClient.builder()
					.baseUrl("http://localhost:8081")
					.defaultHeaders(headers -> headers.setBasicAuth("user", "popcorn"))
					.build();

			String overdue = client.get()
					.uri("/api/rewatch/overdue")
					.retrieve()
					.body(String.class);
			System.out.println("OVERDUE FAVORITES: " + overdue);

			String pick = client.get()
					.uri("/api/rewatch?mood=nostalgic")
					.retrieve()
					.body(String.class);
			System.out.println("TONIGHT'S PICK: " + pick);
		};
	}
}
