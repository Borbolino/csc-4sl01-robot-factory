package fr.tp.inf112.projects.robotsim.app;

import java.util.logging.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.tp.inf112.projects.robotsim.model.TestRobotSimSerializationJSON;

/**
 * Runs the monolithic simulator with a factory model that was converted into JSON text and back, to check that
 * the model read back from JSON can still be simulated.
 */
public class RoundTripSimulatorApplication {

	private static final Logger LOGGER = Logger.getLogger(RoundTripSimulatorApplication.class.getName());

	public static void main(String[] args)
			throws JsonProcessingException {
		LOGGER.info("Starting the robot simulator with a JSON round-tripped factory model...");

		SimulatorApplication.openViewer(TestRobotSimSerializationJSON.createRoundTripFactory(), true);
	}
}
