package fr.tp.inf112.projects.robotsim.app;

import java.util.Properties;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;

import fr.tp.inf112.projects.robotsim.model.Factory;

/**
 * Kafka settings shared by the simulation microservice, which publishes the simulation events, and the simulator
 * viewer, which consumes them.
 */
public final class SimulationServiceUtils {

	public static final String BOOTSTRAP_SERVERS = "localhost:9092";

	private static final String GROUP_ID = "Factory-Simulation-Group";

	/**
	 * A viewer only needs the events published while it is watching, not the history of the topic: the events of a
	 * previous run would show an old state, and the last one (simulation stopped) would end the consumption.
	 */
	private static final String AUTO_OFFSET_RESET = "latest";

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

	/**
	 * Each consumer gets its own group so that every viewer receives all the events of the topic (consumers of the
	 * same group share them).
	 */
	public static Properties getDefaultConsumerProperties() {
		final Properties props = new Properties();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID + "-" + UUID.randomUUID());
		props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, AUTO_OFFSET_RESET);

		return props;
	}
}
