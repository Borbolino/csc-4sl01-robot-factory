package fr.tp.slr201.tutorials.consumingrest;

/**
 * Client-side copy of the resource returned by the rest-service {@code /greeting} endpoint.
 */
public record Greeting(long id, String content) {
}
