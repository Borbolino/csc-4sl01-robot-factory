package fr.tp.slr201.tutorials.consumingrest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Consuming a RESTful Web Service: on startup, calls the rest-service {@code /greeting}
 * endpoint, lets Jackson turn the JSON into a {@link Greeting} and logs it.
 * Start rest-service first.
 */
@SpringBootApplication
public class ConsumingRestApplication {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConsumingRestApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(ConsumingRestApplication.class, args);
	}

	@Bean
	public CommandLineRunner run(@Value("${greeting.service.url}") String serviceUrl) {
		return args -> {
			try {
				final Greeting greeting = RestClient.create(serviceUrl).get()
						.uri(uriBuilder -> uriBuilder.path("/greeting").queryParam("name", "Robot").build())
						.retrieve()
						.body(Greeting.class);
				LOGGER.info("Received {}", greeting);
			} catch (RestClientException ex) {
				LOGGER.error("Could not call the greeting service at {}.", serviceUrl, ex);
			}
		};
	}
}
