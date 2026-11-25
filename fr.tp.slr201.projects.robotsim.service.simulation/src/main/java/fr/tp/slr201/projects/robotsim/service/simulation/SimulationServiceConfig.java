package fr.tp.slr201.projects.robotsim.service.simulation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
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
	 * Reads the factory models from the persistence server. No canvas chooser is
	 * needed since the service never asks a user to pick a model.
	 */
	@Bean
	CanvasPersistenceManager persistenceManager(@Value("${persistence.server.host}") final String host,
			@Value("${persistence.server.port}") final int port) {
		return new RemoteFactoryPersistenceManager(null, new RemotePersistenceClient(host, port));
	}
}
