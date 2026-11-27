package fr.tp.slr201.tutorials.restservice;

/**
 * Resource representation returned by {@link GreetingController}, serialized to JSON by Jackson.
 */
public record Greeting(long id, String content) {
}
