package fr.tp.slr201.projects.robotsim.service.simulation;

import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.robotsim.app.SimulationServiceUtils;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.notifier.FactoryModelChangedNotifier;

/**
 * Publishes each change of a simulated factory model as an event to the Kafka topic of the model, instead of
 * notifying observers directly. The event value is the factory model itself, serialized into JSON text.
 */
public class KafkaFactoryModelChangeNotifier implements FactoryModelChangedNotifier {

	private static final Logger LOGGER = LoggerFactory.getLogger(KafkaFactoryModelChangeNotifier.class);

	private final Factory factoryModel;

	private final KafkaTemplate<String, Factory> simulationEventTemplate;

	private final String topicName;

	/**
	 * Creates the topic of the factory model if it does not exist yet.
	 */
	public KafkaFactoryModelChangeNotifier(final Factory factoryModel,
			final KafkaTemplate<String, Factory> simulationEventTemplate,
			final KafkaAdmin kafkaAdmin) {
		this.factoryModel = factoryModel;
		this.simulationEventTemplate = simulationEventTemplate;
		topicName = SimulationServiceUtils.getTopicName(factoryModel);

		final NewTopic topic = TopicBuilder.name(topicName).build();
		kafkaAdmin.createOrModifyTopics(topic);
	}

	@Override
	public void notifyObservers() {
		final Message<Factory> factoryMessage = MessageBuilder.withPayload(factoryModel)
				.setHeader(KafkaHeaders.TOPIC, topicName)
				.build();

		simulationEventTemplate.send(factoryMessage).whenComplete((result, ex) -> {
			if (ex != null) {
				LOGGER.error("Could not publish a simulation event of factory model '{}'.", factoryModel.getId(), ex);
			}
		});
	}

	/**
	 * Observers do not register here: they consume the events of the topic.
	 */
	@Override
	public boolean addObserver(final Observer observer) {
		return false;
	}

	@Override
	public boolean removeObserver(final Observer observer) {
		return false;
	}
}
