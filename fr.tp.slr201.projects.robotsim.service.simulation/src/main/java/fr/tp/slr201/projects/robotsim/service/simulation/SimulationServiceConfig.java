package fr.tp.slr201.projects.robotsim.service.simulation;

import java.util.Map;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.app.SimulationServiceUtils;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryJsonMapper;
import fr.tp.inf112.projects.robotsim.persistence.RemoteFactoryPersistenceManager;
import fr.tp.inf112.projects.robotsim.persistence.RemotePersistenceClient;

@Configuration
public class SimulationServiceConfig {

	/**
	 * Replaces the object mapper of Spring so that the factory models sent by the REST methods carry their type
	 * information, which the simulator viewer needs to read them back.
	 */
	@Bean
	@Primary
	ObjectMapper objectMapper() {
		return FactoryJsonMapper.create();
	}

	/**
	 * The simulation events are serialized with the same object mapper as the REST responses, so the viewer reads
	 * them back the same way. This is why the producer is configured in code rather than in application.properties.
	 */
	@Bean
	ProducerFactory<String, Factory> producerFactory() {
		final Map<String, Object> config = Map.of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
				SimulationServiceUtils.BOOTSTRAP_SERVERS);

		final JsonSerializer<Factory> factorySerializer = new JsonSerializer<>(objectMapper());

		return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), factorySerializer);
	}

	@Bean
	@Primary
	KafkaTemplate<String, Factory> kafkaTemplate() {
		return new KafkaTemplate<>(producerFactory());
	}

	/**
	 * Creates the topics of the simulated factory models, on the same Kafka server as the producer.
	 */
	@Bean
	KafkaAdmin kafkaAdmin() {
		return new KafkaAdmin(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, SimulationServiceUtils.BOOTSTRAP_SERVERS));
	}

	/**
	 * Reads the factory models from the persistence server. No canvas chooser is
	 * needed since the service never asks a user to pick a model.
	 */
	@Bean
	CanvasPersistenceManager persistenceManager(@Value("${persistence.server.host}") final String host,
			@Value("${persistence.server.port}") final int port) {
		return new RemoteFactoryPersistenceManager(null, new RemotePersistenceClient(host, port));
	}
}
