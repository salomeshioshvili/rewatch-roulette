package com.example.rewatch;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class RewatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(RewatchApplication.class, args);
	}

	@Bean
	CommandLineRunner demo() {
		return args -> {
			RestClient client = RestClient.create("http://localhost:8081");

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