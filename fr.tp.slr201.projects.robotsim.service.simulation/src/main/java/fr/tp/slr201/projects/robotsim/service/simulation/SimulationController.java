package fr.tp.slr201.projects.robotsim.service.simulation;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.Factory;

/**
 * Runs the simulation of factory models on the server. A model is identified by
 * its ID, which is its file name on the persistence server.
 *
 * All methods are GET so that they can be called from a web browser, e.g.
 * {@code http://localhost:8080/simulation/start/test.factory}.
 */
@RestController
@RequestMapping("/simulation")
public class SimulationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(SimulationController.class);

	private final CanvasPersistenceManager persistenceManager;

	private final KafkaTemplate<String, Factory> simulationEventTemplate;

	private final KafkaAdmin kafkaAdmin;

	/** Factory models simulated by this service, running or stopped, by ID. */
	private final Map<String, Factory> simulatedFactories = new ConcurrentHashMap<>();

	public SimulationController(final CanvasPersistenceManager persistenceManager,
			final KafkaTemplate<String, Factory> simulationEventTemplate,
			final KafkaAdmin kafkaAdmin) {
		this.persistenceManager = persistenceManager;
		this.simulationEventTemplate = simulationEventTemplate;
		this.kafkaAdmin = kafkaAdmin;
	}

	/**
	 * Starts simulating the factory model. The first time, the model is read from the persistence server; a model
	 * that was stopped resumes from where it stopped, like in the local simulator.
	 *
	 * @return {@code true} if the model is being simulated, {@code false} if it could not be read.
	 */
	@GetMapping("/start/{factoryId}")
	public boolean startSimulation(@PathVariable final String factoryId) {
		Factory factory = simulatedFactories.get(factoryId);

		if (factory == null) {
			final Factory readFactory;

			try {
				readFactory = (Factory) persistenceManager.read(factoryId);
			} catch (final IOException | ClassCastException ex) {
				LOGGER.error("Could not read factory model '{}' from the persistence server.", factoryId, ex);

				return false;
			}

			// The changes of the simulated model are published to Kafka instead of notifying observers
			try {
				readFactory.setNotifier(
						new KafkaFactoryModelChangeNotifier(readFactory, simulationEventTemplate, kafkaAdmin));
			} catch (final KafkaException ex) {
				LOGGER.error("Could not create the Kafka topic of factory model '{}'.", factoryId, ex);

				return false;
			}

			// Another request may have read the same model in the meantime
			final Factory otherFactory = simulatedFactories.putIfAbsent(factoryId, readFactory);
			factory = otherFactory == null ? readFactory : otherFactory;
		}

		// Two requests must not start the robot threads twice
		synchronized (factory) {
			if (factory.isSimulationStarted()) {
				LOGGER.info("Factory model '{}' is already being simulated.", factoryId);

				return true;
			}

			factory.startSimulation();
		}

		LOGGER.info("Started the simulation of factory model '{}'.", factoryId);

		return true;
	}

	/**
	 * @return the factory model being simulated, as it is now.
	 */
	@GetMapping("/{factoryId}")
	public Factory getFactory(@PathVariable final String factoryId) {
		final Factory factory = simulatedFactories.get(factoryId);

		if (factory == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Factory model '" + factoryId + "' is not being simulated.");
		}

		LOGGER.debug("Returning factory model '{}'.", factoryId);

		return factory;
	}

	/**
	 * Stops the simulation of the factory model. The model is kept so that clients can read its final state (with
	 * {@code simulationStarted} false) and so that it can be started again.
	 *
	 * @return {@code true} if the model was simulated by this service, {@code false} otherwise.
	 */
	@GetMapping("/stop/{factoryId}")
	public boolean stopSimulation(@PathVariable final String factoryId) {
		final Factory factory = simulatedFactories.get(factoryId);

		if (factory == null) {
			LOGGER.warn("Cannot stop factory model '{}': it is not simulated by this service.", factoryId);

			return false;
		}

		synchronized (factory) {
			factory.stopSimulation();
		}

		LOGGER.info("Stopped the simulation of factory model '{}'.", factoryId);

		return true;
	}
}
