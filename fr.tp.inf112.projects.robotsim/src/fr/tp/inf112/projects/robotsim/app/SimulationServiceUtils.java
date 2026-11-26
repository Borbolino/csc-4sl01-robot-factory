package fr.tp.inf112.projects.robotsim.app;

import fr.tp.inf112.projects.robotsim.model.Factory;

/**
 * Kafka settings shared by the simulation microservice, which publishes the simulation events, and the simulator
 * viewer, which consumes them.
 */
public final class SimulationServiceUtils {

	public static final String BOOTSTRAP_SERVERS = "localhost:9092";

	private static final String TOPIC = "simulation-";

	private SimulationServiceUtils() {
	}

	/**
	 * @return the name of the topic of the simulation events of the factory model. Kafka topic names may only
	 *         contain letters, digits, '.', '_' and '-', so other characters of the model ID are replaced.
	 */
	public static String getTopicName(final Factory factoryModel) {
		return TOPIC + factoryModel.getId().replaceAll("[^a-zA-Z0-9._-]", "_");
	}
}
