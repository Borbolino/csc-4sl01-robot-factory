package fr.tp.slr201.tutorials.restservice;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Building a RESTful Web Service: answers {@code GET /greeting?name=...} with a JSON
 * {@link Greeting} such as {@code {"id":1,"content":"Hello, World!"}}.
 */
@RestController
public class GreetingController {

	private static final Logger LOGGER = LoggerFactory.getLogger(GreetingController.class);

	private static final String TEMPLATE = "Hello, %s!";

	private final AtomicLong counter = new AtomicLong();

	@GetMapping("/greeting")
	public Greeting greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
		LOGGER.info("Greeting requested for '{}'.", name);

		return new Greeting(counter.incrementAndGet(), String.format(TEMPLATE, name));
	}
}
